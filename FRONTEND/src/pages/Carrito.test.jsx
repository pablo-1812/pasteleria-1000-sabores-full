import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { guardarCarrito, obtenerCarrito } from '../utils/carritoStorage.js';

const comprar = vi.fn();
const auth = { autenticado: true, rol: 'CLIENTE' };

vi.mock('../api/boletasApi.js', () => ({
  comprar: (...args) => comprar(...args),
  codigoBoleta: id => 'BOL' + String(id).padStart(5, '0')
}));
vi.mock('../api/cuponesApi.js', () => ({
  validarCupon: vi.fn().mockResolvedValue({ codigo: 'DULCE10', porcentaje: 10 })
}));
vi.mock('../context/AuthContext.jsx', () => ({
  useAuth: () => ({
    autenticado: auth.autenticado,
    tieneRol: (...roles) => auth.autenticado && roles.includes(auth.rol)
  })
}));
vi.mock('../components/Header.jsx', () => ({ default: () => <header /> }));

import Carrito from './Carrito.jsx';

describe('Carrito (integración con la API simulada)', () => {
  beforeEach(() => {
    localStorage.clear();
    comprar.mockReset();
    auth.autenticado = true;
    auth.rol = 'CLIENTE';
    guardarCarrito([{ productoId: 5, codigo: 'P1001', nombre: 'Mousse', precio: 5000, mensaje: 'Hola', cantidad: 2 }]);
  });

  it('al confirmar envía productoId, cantidad, mensaje y cupón al backend y vacía el carrito', async () => {
    comprar.mockResolvedValue({ id: 7, subtotal: 10000, descuento: 1000, total: 9000 });
    render(<MemoryRouter><Carrito /></MemoryRouter>);

    fireEvent.change(screen.getByPlaceholderText('Ej: FELICES50'), { target: { value: 'dulce10' } });
    fireEvent.click(screen.getByRole('button', { name: 'Aplicar' }));
    await screen.findByText(/DULCE10/);

    fireEvent.click(screen.getByRole('button', { name: 'Confirmar Pedido' }));

    await waitFor(() =>
      expect(comprar).toHaveBeenCalledWith([{ productoId: 5, cantidad: 2, mensaje: 'Hola' }], 'DULCE10')
    );
    expect(await screen.findByText('BOL00007')).toBeInTheDocument();
    expect(obtenerCarrito()).toEqual([]);
  });

  it('muestra el error del backend (ej: sin stock) y no vacía el carrito', async () => {
    comprar.mockRejectedValue({ response: { data: { message: 'Stock insuficiente para Mousse' } } });
    render(<MemoryRouter><Carrito /></MemoryRouter>);

    fireEvent.click(screen.getByRole('button', { name: 'Confirmar Pedido' }));

    expect(await screen.findByText('Stock insuficiente para Mousse')).toBeInTheDocument();
    expect(obtenerCarrito()).toHaveLength(1);
  });

  it('sin sesión no llama al backend (pide iniciar sesión)', () => {
    auth.autenticado = false;
    render(<MemoryRouter><Carrito /></MemoryRouter>);
    fireEvent.click(screen.getByRole('button', { name: 'Inicia sesión para comprar' }));
    expect(comprar).not.toHaveBeenCalled();
  });
});

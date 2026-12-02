import { describe, it, expect, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import ProductoCard from './ProductoCard.jsx';
import { obtenerCarrito } from '../utils/carritoStorage.js';

// Producto tal como lo entrega la API
const producto = {
  id: 1,
  codigo: 'TC001',
  categoriaId: 1,
  categoriaNombre: 'Cuadradas',
  nombre: 'Torta Cuadrada de Chocolate',
  descripcion: 'Chocolate con ganache.',
  precio: 45000,
  stock: 10,
  stockCritico: 5,
  oferta: false,
  precioOferta: null,
  activo: true
};

describe('ProductoCard', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('muestra el nombre, la categoría y el precio del producto', () => {
    render(<ProductoCard producto={producto} />);
    expect(screen.getByText('Torta Cuadrada de Chocolate')).toBeInTheDocument();
    expect(screen.getByText('Cuadradas')).toBeInTheDocument();
    expect(screen.getByText(/45[.,]000 CLP/)).toBeInTheDocument();
  });

  it('al escribir un mensaje y presionar "Añadir al Carrito" guarda el producto', () => {
    render(<ProductoCard producto={producto} />);

    const input = screen.getByLabelText('Mensaje personalizado:');
    fireEvent.change(input, { target: { value: 'Feliz cumpleaños' } });
    fireEvent.click(screen.getByRole('button', { name: 'Añadir al Carrito' }));

    expect(screen.getByRole('button', { name: /añadido/i })).toBeDisabled();
    const carrito = obtenerCarrito();
    expect(carrito).toHaveLength(1);
    expect(carrito[0].productoId).toBe(1);
    expect(carrito[0].mensaje).toBe('Feliz cumpleaños');
  });

  it('si no hay stock el botón queda deshabilitado', () => {
    render(<ProductoCard producto={{ ...producto, stock: 0 }} />);
    expect(screen.getByRole('button', { name: 'Sin stock' })).toBeDisabled();
  });
});

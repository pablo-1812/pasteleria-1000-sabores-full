import { describe, it, expect, vi } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';

// Se simula la API: así se prueba que el catálogo muestra lo que entrega el backend
vi.mock('../api/productosApi.js', () => ({
  listarProductos: vi.fn().mockResolvedValue([
    { id: 1, codigo: 'TC001', nombre: 'Torta de Chocolate', descripcion: 'Rica', categoriaId: 1, categoriaNombre: 'Cuadradas', precio: 45000, stock: 5, stockCritico: 2, oferta: false, precioOferta: null, activo: true },
    { id: 2, codigo: 'P1001', nombre: 'Mousse', descripcion: 'Liviano', categoriaId: 3, categoriaNombre: 'Postres', precio: 5000, stock: 5, stockCritico: 2, oferta: false, precioOferta: null, activo: true },
    { id: 3, codigo: 'X1', nombre: 'Producto Oculto', descripcion: '', categoriaId: 3, categoriaNombre: 'Postres', precio: 1000, stock: 5, stockCritico: 2, oferta: false, precioOferta: null, activo: false }
  ])
}));
vi.mock('../api/categoriasApi.js', () => ({
  listarCategorias: vi.fn().mockResolvedValue([
    { id: 1, nombre: 'Cuadradas', descripcion: '' },
    { id: 3, nombre: 'Postres', descripcion: '' }
  ])
}));
vi.mock('../components/Header.jsx', () => ({ default: () => <header /> }));

import Catalogo from './Catalogo.jsx';

describe('Catalogo (integración con la API simulada)', () => {
  it('muestra los productos activos que entrega el backend', async () => {
    render(<MemoryRouter><Catalogo /></MemoryRouter>);
    expect(await screen.findByText('Torta de Chocolate')).toBeInTheDocument();
    expect(screen.getByText('Mousse')).toBeInTheDocument();
    expect(screen.queryByText('Producto Oculto')).not.toBeInTheDocument();
  });

  it('crea los filtros con las categorías del backend y filtra', async () => {
    render(<MemoryRouter><Catalogo /></MemoryRouter>);
    await screen.findByText('Torta de Chocolate');
    fireEvent.click(screen.getByRole('button', { name: 'Postres' }));
    expect(screen.queryByText('Torta de Chocolate')).not.toBeInTheDocument();
    expect(screen.getByText('Mousse')).toBeInTheDocument();
  });
});

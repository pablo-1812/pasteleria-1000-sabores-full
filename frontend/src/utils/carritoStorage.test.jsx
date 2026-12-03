import { describe, it, expect, beforeEach } from 'vitest';
import { CARRITO_KEY, obtenerCarrito, guardarCarrito, agregarAlCarrito } from './carritoStorage.js';

// Producto tal como lo entrega la API (GET /api/v1/productos)
const torta = { id: 1, codigo: 'TC001', nombre: 'Torta Cuadrada de Chocolate', precio: 45000, oferta: false, precioOferta: null };
const enOferta = { id: 2, codigo: 'TC002', nombre: 'Torta Cuadrada de Frutas', precio: 50000, oferta: true, precioOferta: 45000 };

describe('carritoStorage', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('obtenerCarrito devuelve una lista vacía si no hay nada guardado', () => {
    expect(obtenerCarrito()).toEqual([]);
  });

  it('guardarCarrito y obtenerCarrito guardan y recuperan los datos', () => {
    const carrito = [{ productoId: 1, codigo: 'TC001', cantidad: 2 }];
    guardarCarrito(carrito);
    expect(obtenerCarrito()).toEqual(carrito);
    expect(localStorage.getItem(CARRITO_KEY)).toBe(JSON.stringify(carrito));
  });

  it('agregarAlCarrito guarda el productoId (lo necesita el backend) con cantidad 1', () => {
    agregarAlCarrito(torta, 'Feliz cumpleaños');
    const carrito = obtenerCarrito();
    expect(carrito).toHaveLength(1);
    expect(carrito[0].productoId).toBe(1);
    expect(carrito[0].mensaje).toBe('Feliz cumpleaños');
    expect(carrito[0].cantidad).toBe(1);
  });

  it('agregar el mismo producto con el mismo mensaje suma la cantidad', () => {
    agregarAlCarrito(torta, 'Hola');
    agregarAlCarrito(torta, 'Hola');
    const carrito = obtenerCarrito();
    expect(carrito).toHaveLength(1);
    expect(carrito[0].cantidad).toBe(2);
  });

  it('el mismo producto con otro mensaje queda como una fila distinta', () => {
    agregarAlCarrito(torta, 'Hola');
    agregarAlCarrito(torta, 'Chao');
    expect(obtenerCarrito()).toHaveLength(2);
  });

  it('usa el precio de oferta cuando el producto está en oferta', () => {
    agregarAlCarrito(enOferta, '');
    expect(obtenerCarrito()[0].precio).toBe(45000);
  });

  it('descarta ítems antiguos que no tienen productoId', () => {
    localStorage.setItem(CARRITO_KEY, JSON.stringify([{ codigo: 'VIEJO', cantidad: 1 }]));
    expect(obtenerCarrito()).toEqual([]);
  });
});

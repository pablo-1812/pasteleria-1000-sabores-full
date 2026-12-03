import { useState, useEffect } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import useTitulo from '../utils/useTitulo.js';
import { obtenerCarrito, guardarCarrito } from '../utils/carritoStorage.js';
import { formatearCLP } from '../utils/formato.js';
import { useAuth } from '../context/AuthContext.jsx';
import { comprar, codigoBoleta } from '../api/boletasApi.js';
import { validarCupon } from '../api/cuponesApi.js';
import { mensajeError } from '../api/errores.js';
import estiloInicio from '../styles/inicio.css?inline';
import estiloCarrito from '../styles/carrito.css?inline';

export default function Carrito() {
  useTitulo('Carrito - Pasteleria mil sabores');

  const { autenticado, tieneRol } = useAuth();
  const navigate = useNavigate();
  const ubicacion = useLocation();

  const [items, setItems] = useState(() => obtenerCarrito());
  const [codigoCupon, setCodigoCupon] = useState('');
  const [cupon, setCupon] = useState(null); // { codigo, porcentaje } validado por el backend
  const [aviso, setAviso] = useState(null); // { tipo: 'success' | 'danger' | 'info', texto }
  const [boletaCreada, setBoletaCreada] = useState(null);
  const [comprando, setComprando] = useState(false);

  // El carrito se guarda en el navegador hasta confirmar la compra
  useEffect(() => {
    guardarCarrito(items);
  }, [items]);

  // Estos montos son solo una vista previa: el total real lo calcula el backend al comprar
  const subtotalGeneral = items.reduce((acc, item) => acc + item.precio * item.cantidad, 0);
  const montoDescuento = cupon ? Math.round((subtotalGeneral * cupon.porcentaje) / 100) : 0;
  const totalPagar = subtotalGeneral - montoDescuento;

  const cambiarCantidad = (indice, valor) => {
    let cantidad = parseInt(valor);
    if (isNaN(cantidad) || cantidad < 1) cantidad = 1;
    if (cantidad > 100) cantidad = 100;
    setItems(items.map((item, i) => (i === indice ? { ...item, cantidad } : item)));
  };

  const eliminarItem = indice => {
    setItems(items.filter((_, i) => i !== indice));
  };

  const aplicarCupon = async () => {
    const codigo = codigoCupon.trim().toUpperCase();
    if (codigo === '') {
      setAviso({ tipo: 'info', texto: 'Por favor, ingresa un código de descuento.' });
      return;
    }
    try {
      const valido = await validarCupon(codigo); // GET /api/v1/cupones/{codigo}
      setCupon(valido);
      setAviso({ tipo: 'success', texto: `Cupón "${valido.codigo}" aplicado (${valido.porcentaje}% de descuento).` });
    } catch (e) {
      setCupon(null);
      setAviso({ tipo: 'danger', texto: mensajeError(e, 'El código promocional ingresado no es válido.') });
    }
  };

  const reiniciarCarrito = () => {
    setItems([]);
    setCupon(null);
    setCodigoCupon('');
  };

  const vaciarCarrito = () => {
    if (items.length === 0) {
      setAviso({ tipo: 'info', texto: 'El carrito ya está vacío.' });
      return;
    }
    if (confirm('¿Estás seguro de que deseas vaciar tu carrito?')) {
      reiniciarCarrito();
      setAviso(null);
    }
  };

  const confirmarPedido = async () => {
    if (items.length === 0) {
      setAviso({ tipo: 'info', texto: 'No tienes productos en tu carrito para realizar el pedido.' });
      return;
    }
    // Para comprar hay que iniciar sesión; después del login vuelve al carrito
    if (!autenticado) {
      navigate('/usuario/inicio-sesion', { state: { desde: ubicacion } });
      return;
    }
    if (!tieneRol('CLIENTE', 'ADMIN')) {
      setAviso({ tipo: 'danger', texto: 'Tu rol no permite realizar compras. Ingresa con una cuenta de cliente.' });
      return;
    }

    setComprando(true);
    setAviso(null);
    try {
      // POST /api/v1/boletas: el backend valida stock, calcula precios y guarda la boleta en MySQL
      const boleta = await comprar(
        items.map(i => ({ productoId: i.productoId, cantidad: i.cantidad, mensaje: i.mensaje || null })),
        cupon ? cupon.codigo : null
      );
      setBoletaCreada(boleta);
      reiniciarCarrito();
    } catch (e) {
      setAviso({ tipo: 'danger', texto: mensajeError(e, 'No se pudo completar la compra.') });
    } finally {
      setComprando(false);
    }
  };

  return (
    <>
      <style>{estiloInicio + '\n' + estiloCarrito}</style>

      <Header />

      <main>
        <section className="contenedor-principal container py-4">
          <h2 className="portada-titulo">Tu Carrito de Compras</h2>
          <p className="portada-baja">
            Revisa tus productos seleccionados, ingresa tu cupón y confirma la compra.
          </p>

          {aviso && (
            <div className={`alert alert-${aviso.tipo}`} role="alert">
              {aviso.texto}
            </div>
          )}

          {boletaCreada && (
            <div className="alert alert-success" role="status">
              <h3 className="h5">¡Gracias por tu compra en Pastelería Mil Sabores!</h3>
              <p className="mb-1">
                Boleta <strong>{codigoBoleta(boletaCreada.id)}</strong> por{' '}
                <strong>{formatearCLP(boletaCreada.total)}</strong>
                {boletaCreada.descuento > 0 && ` (descuento ${formatearCLP(boletaCreada.descuento)})`}.
              </p>
              <Link to="/mis-compras" className="alert-link">Ver mis compras</Link>
            </div>
          )}

          <div className="row g-4 align-items-start">
            {/* Columna izquierda: tabla de productos */}
            <div className="col-12 col-lg-8">
              <div className="card-carrito">
                <div className="table-responsive">
                  <table className="tabla-carrito table align-middle mb-0">
                    <thead>
                      <tr>
                        <th>Producto</th>
                        <th>Mensaje</th>
                        <th>Precio</th>
                        <th>Cantidad</th>
                        <th>Subtotal</th>
                        <th>Acción</th>
                      </tr>
                    </thead>
                    <tbody id="itemsCarrito">
                      {items.length === 0 ? (
                        <tr>
                          <td colSpan="6" className="carrito-vacio text-center text-muted py-4">
                            Tu carrito está vacío
                          </td>
                        </tr>
                      ) : (
                        items.map((item, i) => (
                          <tr key={`${item.productoId}|${item.mensaje}`}>
                            <td className="prod-nombre">{item.nombre}</td>
                            <td className="prod-mensaje">{item.mensaje ? `"${item.mensaje}"` : '-'}</td>
                            <td className="prod-precio">{formatearCLP(item.precio)}</td>
                            <td>
                              <input
                                type="number"
                                value={item.cantidad}
                                min="1"
                                max="100"
                                className="campo-cantidad form-control form-control-sm"
                                onChange={e => cambiarCantidad(i, e.target.value)}
                              />
                            </td>
                            <td className="prod-subtotal">{formatearCLP(item.precio * item.cantidad)}</td>
                            <td>
                              <button
                                type="button"
                                className="btn-eliminar btn btn-sm"
                                onClick={() => eliminarItem(i)}
                              >
                                Eliminar
                              </button>
                            </td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>

            {/* Columna derecha: cupón + resumen */}
            <div className="col-12 col-lg-4">
              <div className="card-resumen">
                <div className="bloque-cupon">
                  <h3 className="resumen-titulo">Código de Descuento</h3>
                  <p className="texto-cupon">Ingresa tu código promocional:</p>
                  <div className="cupon-box input-group">
                    <input
                      type="text"
                      id="codigoCupon"
                      className="form-control"
                      placeholder="Ej: FELICES50"
                      value={codigoCupon}
                      onChange={e => setCodigoCupon(e.target.value)}
                    />
                    <button type="button" id="btnAplicarCupon" className="btn" onClick={aplicarCupon}>
                      Aplicar
                    </button>
                  </div>
                </div>

                <hr className="separador" />

                <div className="resumen-pedido">
                  <h3 className="resumen-titulo">Resumen del Pedido</h3>

                  <div className="fila-resumen d-flex justify-content-between">
                    <span>Subtotal:</span>
                    <span id="subtotal">
                      <strong>{formatearCLP(subtotalGeneral)}</strong>
                    </span>
                  </div>

                  <div className="fila-resumen d-flex justify-content-between">
                    <span>Descuento:</span>
                    <span id="descuento">
                      <strong>{formatearCLP(montoDescuento)}</strong>
                    </span>
                  </div>

                  <div className="fila-resumen fila-total d-flex justify-content-between">
                    <span>Total a pagar:</span>
                    <strong id="total">{formatearCLP(totalPagar)}</strong>
                  </div>

                  <div className="acciones-carrito d-grid gap-2">
                    <button
                      type="button"
                      className="btn-confirmar btn"
                      onClick={confirmarPedido}
                      disabled={comprando}
                    >
                      {comprando ? 'Procesando…' : autenticado ? 'Confirmar Pedido' : 'Inicia sesión para comprar'}
                    </button>
                    <button type="button" className="btn-vaciar btn" onClick={vaciarCarrito}>
                      Vaciar Carrito
                    </button>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>
      </main>

      <Footer />
    </>
  );
}
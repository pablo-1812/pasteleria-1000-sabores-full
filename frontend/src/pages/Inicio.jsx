import { Link } from 'react-router-dom';
import Header from '../components/Header.jsx';
import Footer from '../components/Footer.jsx';
import useTitulo from '../utils/useTitulo.js';
import estilos from '../styles/inicio.css?inline';

export default function Inicio() {
  useTitulo('Pasteleria mil sabores');

  return (
    <>
      <style>{estilos}</style>

      <Header mostrarInicio={false} />

      <main>
        {/* Portada con el video de la pastelería de fondo */}
        <section className="hero-inicio">
          <video
            className="hero-video"
            src="/multimedia/video pasteleria.mp4"
            loop
            autoPlay
            muted
            playsInline
          ></video>
          <div className="hero-capa"></div>
          <div className="container hero-contenido">
            <span className="hero-etiqueta">Pastelería chilena desde hace 50 años</span>
            <h2 className="hero-titulo">50 años creando momentos dulces</h2>
            <p className="hero-texto">
              Nuestra historia nos inspira, nuestra calidad nos representa
              y la innovación nos impulsa a seguir creciendo.
            </p>
            <div className="d-flex flex-wrap gap-2">
              <Link className="btn btn-rosa btn-lg" to="/catalogo">Ver catálogo</Link>
              <Link className="btn btn-crema btn-lg" to="/contactanos">Contáctanos</Link>
            </div>
          </div>
        </section>

        {/* Datos destacados */}
        <section className="container destacados-inicio">
          <div className="row g-3">
            <div className="col-12 col-md-4">
              <div className="destacado">
                <span className="destacado-icono">
                  <img src="/multimedia/logo pasteleria.png" alt="" />
                </span>
                <div>
                  <strong>50 años</strong>
                  <p className="mb-0">de tradición en repostería chilena</p>
                </div>
              </div>
            </div>
            <div className="col-12 col-md-4">
              <div className="destacado">
                <span className="destacado-icono">
                  <img src="/multimedia/iconos/inicio-guinness.png" alt="" />
                </span>
                <div>
                  <strong>Récord Guinness</strong>
                  <p className="mb-0">parte de la torta más grande del mundo (1995)</p>
                </div>
              </div>
            </div>
            <div className="col-12 col-md-4">
              <div className="destacado">
                <span className="destacado-icono">
                  <img src="/multimedia/iconos/inicio-personalizable.png" alt="" />
                </span>
                <div>
                  <strong>Personalizable</strong>
                  <p className="mb-0">agrega tu propio mensaje a cada torta</p>
                </div>
              </div>
            </div>
          </div>
        </section>

        <section className="portada-index container">
          <div className="row g-4">
            <div className="col-12">
              <div className="card-index-texto">
                <h2 className="portada-titulo">¿Quiénes somos?</h2>
                <p className="portada-baja">
                  Pastelería 1000 Sabores es una pastelería chilena con una historia de 50 años,
                  dedicada a crear productos de repostería de alta calidad para acompañar los momentos más
                  especiales de nuestros clientes.
                </p>

                <p className="portada-baja">
                  A lo largo de nuestra trayectoria, nos hemos convertido en un referente de la
                  repostería chilena. Uno de nuestros grandes hitos ocurrió en 1995, cuando participamos en la creación de la
                  torta más grande del mundo, formando parte de un récord Guinness que quedó marcado en nuestra historia.
                </p>

                <p className="portada-baja mb-0">
                  Hoy, seguimos celebrando nuestras raíces, pero mirando hacia el futuro. Por eso,
                  buscamos entregar una experiencia de compra moderna, accesible y sencilla, acercando
                  nuestros productos a más personas a través de nuestra tienda online.
                </p>
              </div>
            </div>

            <div className="col-12 col-md-6">
              <div className="card-index-texto tarjeta-mision h-100">
                <span className="tarjeta-mision-icono">
                  <img src="/multimedia/iconos/inicio-mision.png" alt="" />
                </span>
                <h2 className="portada-titulo">Nuestra misión</h2>
                <p className="portada-baja mb-0">
                  Ofrecer una experiencia dulce y memorable, entregando
                  tortas y productos de repostería de alta calidad para todas las ocasiones, mientras mantenemos
                  vivas nuestras raíces históricas y fomentamos la creatividad en el mundo de la repostería.
                </p>
              </div>
            </div>

            <div className="col-12 col-md-6">
              <div className="card-index-texto tarjeta-mision h-100">
                <span className="tarjeta-mision-icono">
                  <img src="/multimedia/iconos/inicio-vision.png" alt="" />
                </span>
                <h2 className="portada-titulo">Nuestra visión</h2>
                <p className="portada-baja mb-0">
                  Convertirnos en la tienda online líder de productos de
                  repostería en Chile, destacándonos por nuestra innovación, calidad y por generar un
                  impacto positivo en la comunidad.
                </p>
              </div>
            </div>
          </div>
        </section>
      </main>

      <Footer />
    </>
  );
}

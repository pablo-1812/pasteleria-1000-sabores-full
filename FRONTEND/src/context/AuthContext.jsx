import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { loginRequest, registerRequest } from '../api/authApi.js';
import { EVENTO_LOGOUT, renovarTokens } from '../api/clients.js';
import { borrarAuth, decodificarJwt, guardarAuth, leerAuth, tokenVencido } from '../api/tokenStorage.js';

const AuthContext = createContext(null);


export function AuthProvider({ children }) {
  const navigate = useNavigate();
  const [auth, setAuth] = useState(null);
  const [cargando, setCargando] = useState(true); 

  const cerrarLocal = useCallback(() => {
    borrarAuth();
    setAuth(null);
  }, []);


  useEffect(() => {
    let activo = true;
    async function restaurar() {
      const guardada = leerAuth();
      if (!guardada || !guardada.accessToken || !guardada.refreshToken) {
        borrarAuth();
      } else if (!tokenVencido(guardada.accessToken)) {
        if (activo) setAuth(guardada);
      } else if (!tokenVencido(guardada.refreshToken)) {
        try {
          const nueva = await renovarTokens();
          if (activo) setAuth(nueva);
        } catch (e) {
          borrarAuth();
        }
      } else {
        borrarAuth(); 
      }
      if (activo) setCargando(false);
    }
    restaurar();
    return () => {
      activo = false;
    };
  }, []);

  useEffect(() => {
    const alForzarLogout = () => {
      setAuth(null);
      navigate('/usuario/inicio-sesion', { replace: true });
    };
    const alCambiarOtraPestana = e => {
      if (e.key === 'ms_auth') setAuth(leerAuth());
    };
    window.addEventListener(EVENTO_LOGOUT, alForzarLogout);
    window.addEventListener('storage', alCambiarOtraPestana);
    return () => {
      window.removeEventListener(EVENTO_LOGOUT, alForzarLogout);
      window.removeEventListener('storage', alCambiarOtraPestana);
    };
  }, [navigate]);


  useEffect(() => {
    if (!auth) return undefined;
    const payload = decodificarJwt(auth.accessToken);
    if (!payload || !payload.exp) return undefined;
    const msHastaRenovar = Math.max(payload.exp * 1000 - Date.now() - 30000, 1000);
    const temporizador = setTimeout(async () => {
      try {
        setAuth(await renovarTokens());
      } catch (e) {
        cerrarLocal();
        navigate('/usuario/inicio-sesion', { replace: true });
      }
    }, msHastaRenovar);
    return () => clearTimeout(temporizador);
  }, [auth, cerrarLocal, navigate]);

  const login = useCallback(async (email, password) => {
    const data = await loginRequest(email, password);
    const nueva = { accessToken: data.accessToken, refreshToken: data.refreshToken, usuario: data.usuario };
    guardarAuth(nueva);
    setAuth(nueva);
    return data.usuario;
  }, []);

  const registrar = useCallback(datos => registerRequest(datos), []);

  const logout = useCallback(() => {
    cerrarLocal();
    navigate('/usuario/inicio-sesion');
  }, [cerrarLocal, navigate]);

  const valor = useMemo(() => {
    const usuario = auth ? auth.usuario : null;
    return {
      usuario,
      rol: usuario ? usuario.rol : null,
      autenticado: !!usuario,
      cargando,
      login,
      registrar,
      logout,
      tieneRol: (...roles) => !!usuario && roles.includes(usuario.rol)
    };
  }, [auth, cargando, login, registrar, logout]);

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth debe usarse dentro de <AuthProvider>');
  return ctx;
}

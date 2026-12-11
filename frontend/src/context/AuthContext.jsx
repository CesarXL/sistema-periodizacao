
import {
  createContext,
  useContext,
  useEffect,
  useState
} from "react";

import authService from "../services/authService";

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(
    () => sessionStorage.getItem("token")
  );

  const [usuario, setUsuario] = useState(null);
  const [carregandoUsuario, setCarregandoUsuario] = useState(true);

  useEffect(() => {
    async function carregarUsuario() {
      if (!token) {
        setUsuario(null);
        setCarregandoUsuario(false);
        return;
      }

      try {
        const dadosUsuario = await authService.buscarMeuUsuario();
        setUsuario(dadosUsuario);
      } catch (error) {
        console.error("Erro ao carregar usuário:", error);
        setUsuario(null);
      } finally {
        setCarregandoUsuario(false);
      }
    }

    carregarUsuario();
  }, [token]);

  async function login(email, senha) {
    const resposta = await authService.login(email, senha);

    sessionStorage.setItem("token", resposta.token);
    setCarregandoUsuario(true);
    setToken(resposta.token);

    return resposta;
  }

  function logout() {
    sessionStorage.removeItem("token");
    setToken(null);
    setUsuario(null);
    setCarregandoUsuario(false);
  }

  const autenticado = Boolean(token);

  return (
    <AuthContext.Provider
      value={{
        token,
        usuario,
        setUsuario,
        autenticado,
        carregandoUsuario,
        login,
        logout
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}

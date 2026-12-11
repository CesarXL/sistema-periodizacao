
import api from "./api";

const authService = {
  async login(email, senha) {
    const response = await api.post("/auth/login", {
      email,
      senha
    });

    return response.data;
  },

  async buscarMeuUsuario() {
    const response = await api.get("/usuarios/me");

    return response.data;
  }
};

export default authService;

package br.com.pratiqueanhembi.repository;

import br.com.pratiqueanhembi.db.ConexaoBanco;
import br.com.pratiqueanhembi.model.PerfilUsuario;
import br.com.pratiqueanhembi.model.Usuario;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UsuarioRepository {

    public List<Usuario> listar() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, nome, cpf, email, cargo, login, senha, perfil FROM usuario ORDER BY nome";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar usuarios: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Usuario> buscarPorId(long id) {
        String sql = "SELECT id, nome, cpf, email, cargo, login, senha, perfil FROM usuario WHERE id = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuario: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        String sql = "SELECT id, nome, cpf, email, cargo, login, senha, perfil FROM usuario WHERE login = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar usuario por login: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public long salvar(Usuario u) {
        String sql = "INSERT INTO usuario (nome, cpf, email, cargo, login, senha, perfil) VALUES (?,?,?,?,?,?,?)";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getCpf());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getCargo());
            ps.setString(5, u.getLogin());
            ps.setString(6, u.getSenha());
            ps.setString(7, u.getPerfil().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar usuario: " + e.getMessage(), e);
        }
        throw new RuntimeException("Nenhum ID gerado para o usuario.");
    }

    public void atualizar(Usuario u) {
        String sql = "UPDATE usuario SET nome=?, cpf=?, email=?, cargo=?, login=?, senha=?, perfil=? WHERE id=?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, u.getNome());
            ps.setString(2, u.getCpf());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getCargo());
            ps.setString(5, u.getLogin());
            ps.setString(6, u.getSenha());
            ps.setString(7, u.getPerfil().name());
            ps.setLong(8, u.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar usuario: " + e.getMessage(), e);
        }
    }

    public void excluir(long id) {
        String sql = "DELETE FROM usuario WHERE id = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir usuario: " + e.getMessage(), e);
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("cpf"),
            rs.getString("email"),
            rs.getString("cargo"),
            rs.getString("login"),
            rs.getString("senha"),
            PerfilUsuario.valueOf(rs.getString("perfil"))
        );
    }
}

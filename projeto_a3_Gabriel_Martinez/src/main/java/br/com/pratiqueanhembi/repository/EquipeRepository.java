package br.com.pratiqueanhembi.repository;

import br.com.pratiqueanhembi.db.ConexaoBanco;
import br.com.pratiqueanhembi.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipeRepository {

    public List<Equipe> listar() {
        List<Equipe> lista = new ArrayList<>();
        String sql = "SELECT id, nome, descricao FROM equipe ORDER BY nome";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                lista.add(new Equipe(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao")));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar equipes: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Equipe> buscarPorId(long id) {
        String sql = "SELECT id, nome, descricao FROM equipe WHERE id = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return Optional.of(new Equipe(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar equipe: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public long salvar(Equipe e) {
        String sql = "INSERT INTO equipe (nome, descricao) VALUES (?, ?)";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, e.getNome());
            ps.setString(2, e.getDescricao());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao salvar equipe: " + ex.getMessage(), ex);
        }
        throw new RuntimeException("Nenhum ID gerado para a equipe.");
    }

    public void atualizar(Equipe e) {
        String sql = "UPDATE equipe SET nome=?, descricao=? WHERE id=?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getNome());
            ps.setString(2, e.getDescricao());
            ps.setLong(3, e.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new RuntimeException("Erro ao atualizar equipe: " + ex.getMessage(), ex);
        }
    }

    public void excluir(long id) {
        String sql = "DELETE FROM equipe WHERE id = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir equipe: " + e.getMessage(), e);
        }
    }

    public List<Usuario> buscarMembros(long equipeId) {
        List<Usuario> lista = new ArrayList<>();
        String sql = """
            SELECT u.id, u.nome, u.cpf, u.email, u.cargo, u.login, u.senha, u.perfil
            FROM usuario u JOIN equipe_membro em ON em.usuario_id = u.id
            WHERE em.equipe_id = ? ORDER BY u.nome
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Usuario(
                        rs.getLong("id"), rs.getString("nome"), rs.getString("cpf"),
                        rs.getString("email"), rs.getString("cargo"), rs.getString("login"),
                        rs.getString("senha"), PerfilUsuario.valueOf(rs.getString("perfil"))
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar membros: " + e.getMessage(), e);
        }
        return lista;
    }

    public void adicionarMembro(long equipeId, long usuarioId) {
        String sql = "INSERT INTO equipe_membro (equipe_id, usuario_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            ps.setLong(2, usuarioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao adicionar membro: " + e.getMessage(), e);
        }
    }

    public void removerMembro(long equipeId, long usuarioId) {
        String sql = "DELETE FROM equipe_membro WHERE equipe_id=? AND usuario_id=?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            ps.setLong(2, usuarioId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao remover membro: " + e.getMessage(), e);
        }
    }

    public List<Projeto> buscarProjetos(long equipeId) {
        List<Projeto> lista = new ArrayList<>();
        String sql = """
            SELECT p.id, p.nome, p.descricao, p.data_inicio, p.data_fim_prevista, p.status,
                   p.gerente_id, u.nome AS gerente_nome
            FROM projeto p
            JOIN equipe_projeto ep ON ep.projeto_id = p.id
            JOIN usuario u ON u.id = p.gerente_id
            WHERE ep.equipe_id = ? ORDER BY p.nome
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Projeto(
                        rs.getLong("id"), rs.getString("nome"), rs.getString("descricao"),
                        rs.getDate("data_inicio").toLocalDate(),
                        rs.getDate("data_fim_prevista").toLocalDate(),
                        StatusProjeto.valueOf(rs.getString("status")),
                        rs.getLong("gerente_id"), rs.getString("gerente_nome")
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar projetos da equipe: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Equipe> buscarPorProjeto(long projetoId) {
        List<Equipe> lista = new ArrayList<>();
        String sql = """
            SELECT e.id, e.nome, e.descricao
            FROM equipe e JOIN equipe_projeto ep ON ep.equipe_id = e.id
            WHERE ep.projeto_id = ? ORDER BY e.nome
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, projetoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    lista.add(new Equipe(rs.getLong("id"), rs.getString("nome"), rs.getString("descricao")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar equipes do projeto: " + e.getMessage(), e);
        }
        return lista;
    }

    public void alocarEmProjeto(long equipeId, long projetoId) {
        String sql = "INSERT INTO equipe_projeto (equipe_id, projeto_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            ps.setLong(2, projetoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao alocar equipe em projeto: " + e.getMessage(), e);
        }
    }

    public void desalocarDeProjeto(long equipeId, long projetoId) {
        String sql = "DELETE FROM equipe_projeto WHERE equipe_id=? AND projeto_id=?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, equipeId);
            ps.setLong(2, projetoId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao desalocar equipe de projeto: " + e.getMessage(), e);
        }
    }
}

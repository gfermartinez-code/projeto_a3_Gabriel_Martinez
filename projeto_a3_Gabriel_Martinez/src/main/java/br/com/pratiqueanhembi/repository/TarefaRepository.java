package br.com.pratiqueanhembi.repository;

import br.com.pratiqueanhembi.db.ConexaoBanco;
import br.com.pratiqueanhembi.model.StatusTarefa;
import br.com.pratiqueanhembi.model.Tarefa;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TarefaRepository {

    public List<Tarefa> listar() {
        List<Tarefa> lista = new ArrayList<>();
        String sql = """
            SELECT t.id, t.nome, t.descricao, t.projeto_id, p.nome AS projeto_nome,
                   t.responsavel_id, u.nome AS responsavel_nome, t.prazo, t.status
            FROM tarefa t
            JOIN projeto p ON p.id = t.projeto_id
            LEFT JOIN usuario u ON u.id = t.responsavel_id
            ORDER BY t.prazo
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar tarefas: " + e.getMessage(), e);
        }
        return lista;
    }

    public List<Tarefa> buscarPorProjeto(long projetoId) {
        List<Tarefa> lista = new ArrayList<>();
        String sql = """
            SELECT t.id, t.nome, t.descricao, t.projeto_id, p.nome AS projeto_nome,
                   t.responsavel_id, u.nome AS responsavel_nome, t.prazo, t.status
            FROM tarefa t
            JOIN projeto p ON p.id = t.projeto_id
            LEFT JOIN usuario u ON u.id = t.responsavel_id
            WHERE t.projeto_id = ? ORDER BY t.prazo
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, projetoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar tarefas do projeto: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Tarefa> buscarPorId(long id) {
        String sql = """
            SELECT t.id, t.nome, t.descricao, t.projeto_id, p.nome AS projeto_nome,
                   t.responsavel_id, u.nome AS responsavel_nome, t.prazo, t.status
            FROM tarefa t
            JOIN projeto p ON p.id = t.projeto_id
            LEFT JOIN usuario u ON u.id = t.responsavel_id
            WHERE t.id = ?
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar tarefa: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public long salvar(Tarefa t) {
        String sql = "INSERT INTO tarefa (nome, descricao, projeto_id, responsavel_id, prazo, status) VALUES (?,?,?,?,?,?)";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNome());
            ps.setString(2, t.getDescricao());
            ps.setLong(3, t.getProjetoId());
            if (t.getResponsavelId() != null) ps.setLong(4, t.getResponsavelId());
            else ps.setNull(4, Types.BIGINT);
            ps.setDate(5, Date.valueOf(t.getPrazo()));
            ps.setString(6, t.getStatus().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar tarefa: " + e.getMessage(), e);
        }
        throw new RuntimeException("Nenhum ID gerado para a tarefa.");
    }

    public void atualizar(Tarefa t) {
        String sql = "UPDATE tarefa SET nome=?, descricao=?, projeto_id=?, responsavel_id=?, prazo=?, status=? WHERE id=?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getNome());
            ps.setString(2, t.getDescricao());
            ps.setLong(3, t.getProjetoId());
            if (t.getResponsavelId() != null) ps.setLong(4, t.getResponsavelId());
            else ps.setNull(4, Types.BIGINT);
            ps.setDate(5, Date.valueOf(t.getPrazo()));
            ps.setString(6, t.getStatus().name());
            ps.setLong(7, t.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar tarefa: " + e.getMessage(), e);
        }
    }

    public void excluir(long id) {
        String sql = "DELETE FROM tarefa WHERE id = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir tarefa: " + e.getMessage(), e);
        }
    }

    private Tarefa mapear(ResultSet rs) throws SQLException {
        long responsavelIdLong = rs.getLong("responsavel_id");
        Long responsavelId = rs.wasNull() ? null : responsavelIdLong;
        return new Tarefa(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getLong("projeto_id"),
            rs.getString("projeto_nome"),
            responsavelId,
            rs.getString("responsavel_nome"),
            rs.getDate("prazo").toLocalDate(),
            StatusTarefa.valueOf(rs.getString("status"))
        );
    }
}

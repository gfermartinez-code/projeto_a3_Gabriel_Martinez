package br.com.pratiqueanhembi.repository;

import br.com.pratiqueanhembi.db.ConexaoBanco;
import br.com.pratiqueanhembi.model.Projeto;
import br.com.pratiqueanhembi.model.StatusProjeto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProjetoRepository {

    public List<Projeto> listar() {
        List<Projeto> lista = new ArrayList<>();
        String sql = """
            SELECT p.id, p.nome, p.descricao, p.data_inicio, p.data_fim_prevista, p.status,
                   p.gerente_id, u.nome AS gerente_nome
            FROM projeto p JOIN usuario u ON u.id = p.gerente_id
            ORDER BY p.nome
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar projetos: " + e.getMessage(), e);
        }
        return lista;
    }

    public Optional<Projeto> buscarPorId(long id) {
        String sql = """
            SELECT p.id, p.nome, p.descricao, p.data_inicio, p.data_fim_prevista, p.status,
                   p.gerente_id, u.nome AS gerente_nome
            FROM projeto p JOIN usuario u ON u.id = p.gerente_id
            WHERE p.id = ?
            """;
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao buscar projeto: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    public long salvar(Projeto p) {
        String sql = "INSERT INTO projeto (nome, descricao, data_inicio, data_fim_prevista, status, gerente_id) VALUES (?,?,?,?,?,?)";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setDate(3, Date.valueOf(p.getDataInicio()));
            ps.setDate(4, Date.valueOf(p.getDataFimPrevista()));
            ps.setString(5, p.getStatus().name());
            ps.setLong(6, p.getGerenteId());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar projeto: " + e.getMessage(), e);
        }
        throw new RuntimeException("Nenhum ID gerado para o projeto.");
    }

    public void atualizar(Projeto p) {
        String sql = "UPDATE projeto SET nome=?, descricao=?, data_inicio=?, data_fim_prevista=?, status=?, gerente_id=? WHERE id=?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getNome());
            ps.setString(2, p.getDescricao());
            ps.setDate(3, Date.valueOf(p.getDataInicio()));
            ps.setDate(4, Date.valueOf(p.getDataFimPrevista()));
            ps.setString(5, p.getStatus().name());
            ps.setLong(6, p.getGerenteId());
            ps.setLong(7, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao atualizar projeto: " + e.getMessage(), e);
        }
    }

    public void excluir(long id) {
        String sql = "DELETE FROM projeto WHERE id = ?";
        try (Connection con = ConexaoBanco.obter();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir projeto: " + e.getMessage(), e);
        }
    }

    private Projeto mapear(ResultSet rs) throws SQLException {
        return new Projeto(
            rs.getLong("id"),
            rs.getString("nome"),
            rs.getString("descricao"),
            rs.getDate("data_inicio").toLocalDate(),
            rs.getDate("data_fim_prevista").toLocalDate(),
            StatusProjeto.valueOf(rs.getString("status")),
            rs.getLong("gerente_id"),
            rs.getString("gerente_nome")
        );
    }
}

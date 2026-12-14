package com.duoc.cafeteria.dao;

import com.duoc.cafeteria.database.ConexionDB;
import com.duoc.cafeteria.model.Bebida;
import com.duoc.cafeteria.model.Cafe;
import com.duoc.cafeteria.model.JugoNatural;
import com.duoc.cafeteria.model.Te;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class BebidasDaoImpl implements BebidasDao {
    private static final String LISTAR = "SELECT "
            + "id, esFria, descripcion, volumenMl, precio, llevaLeche, tipoCafe, esOrganico, variedad, "
            + "fruta, llevaAzucar, frutasPorVaso, gramosAzucar, tipo "
            + "FROM bebidas ORDER BY id";

    private static final String CREAR = "INSERT INTO bebidas "
            + "(esFria, descripcion, volumenMl, precio, llevaLeche, tipoCafe, esOrganico, variedad, "
            + "fruta, llevaAzucar, frutasPorVaso, gramosAzucar, tipo) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String ACTUALIZAR = "UPDATE bebidas SET "
            + "esFria = ?, descripcion = ?, volumenMl = ?, precio = ?, "
            + "llevaLeche = ?, tipoCafe = ?, esOrganico = ?, variedad = ?, "
            + "fruta = ?, llevaAzucar = ?, frutasPorVaso = ?, gramosAzucar = ?, tipo = ? "
            + "WHERE id = ?";

    private static final String ELIMINAR = "DELETE FROM bebidas WHERE id = ?";

    private static final String BUSCAR_POR_ID = "SELECT "
            + "id, esFria, descripcion, volumenMl, precio, llevaLeche, tipoCafe, esOrganico, variedad, "
            + "fruta, llevaAzucar, frutasPorVaso, gramosAzucar, tipo "
            + "FROM bebidas WHERE id = ?";

    @Override
    public List<Bebida> obtenerBebidas() throws BebidasDaoException {
        List<Bebida> listadoDeBebidas = new ArrayList<>();
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(LISTAR);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Bebida b = convertirFilaEnBebida(rs);
                if (b != null) {
                    listadoDeBebidas.add(b);
                }
            }
        } catch (SQLException ex) {
            throw new BebidasDaoException("Error SQL: " + ex.getMessage());
        }
        return listadoDeBebidas;
    }

    @Override
    public Bebida obtenerBebidaPorId(Long id) throws BebidasDaoException {
        Bebida b = null;
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(BUSCAR_POR_ID)
        ) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    b = convertirFilaEnBebida(rs);
                }
            }
        } catch (SQLException ex) {
            throw new BebidasDaoException("Error SQL: " + ex.getMessage());
        }
        return b;
    }

    @Override
    public void crearBebida(Bebida bebida) throws BebidasDaoException {
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(CREAR)
        ) {
            asignarParametros(ps, bebida);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw new BebidasDaoException("Error SQL: " + ex.getMessage());
        }
    }

    @Override
    public void actualizarBebida(Long id, Bebida bebida) throws BebidasDaoException {
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(ACTUALIZAR)
        ) {
            asignarParametros(ps, bebida);
            ps.setLong(14, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new BebidasDaoException("No existe una bebida con ID " + id);
            }
        } catch (SQLException ex) {
            throw new BebidasDaoException("Error SQL: " + ex.getMessage());
        }
    }

    @Override
    public void eliminarBebidaPorId(Long id) throws BebidasDaoException {
        try (
                Connection con = ConexionDB.obtenerConexion();
                PreparedStatement ps = con.prepareStatement(ELIMINAR)
        ) {
            ps.setLong(1, id);
            int filasAfectadas = ps.executeUpdate();
            if (filasAfectadas == 0) {
                throw new BebidasDaoException("No existe una bebida con ID " + id);
            }
        } catch (SQLException ex) {
            throw new BebidasDaoException("Error SQL: " + ex.getMessage());
        }
    }

    private Bebida convertirFilaEnBebida(ResultSet rs) throws SQLException {
        long id = rs.getLong("id");
        boolean esFria = rs.getBoolean("esFria");
        String descripcion = rs.getString("descripcion");
        double volumenMl = rs.getDouble("volumenMl");
        double precio = rs.getDouble("precio");
        String tipo = rs.getString("tipo");

        if (tipo.equals("cafe")) {
            boolean llevaLeche = rs.getBoolean("llevaLeche");
            String tipoCafe = rs.getString("tipoCafe");
            return new Cafe(id, esFria, descripcion, volumenMl, precio, llevaLeche, tipoCafe);
        } else if (tipo.equals("te")) {
            boolean esOrganico = rs.getBoolean("esOrganico");
            String variedad = rs.getString("variedad");
            return new Te(id, esFria, descripcion, volumenMl, precio, esOrganico, variedad);
        } else if (tipo.equals("jugo")) {
            String fruta = rs.getString("fruta");
            boolean llevaAzucar = rs.getBoolean("llevaAzucar");
            int frutasPorVaso = rs.getInt("frutasPorVaso");
            double gramosAzucar = rs.getDouble("gramosAzucar");
            return new JugoNatural(id, esFria, descripcion, volumenMl, precio,
                    fruta, llevaAzucar, frutasPorVaso, gramosAzucar);
        }
        return null;
    }

    private void asignarParametros(PreparedStatement ps, Bebida bebida) throws SQLException {
        ps.setBoolean(1, bebida.isEsFria());
        ps.setString(2, bebida.getDescripcion());
        ps.setDouble(3, bebida.getVolumenMl());
        ps.setDouble(4, bebida.getPrecio());

        ps.setBoolean(5, false);
        ps.setNull(6, Types.VARCHAR);
        ps.setBoolean(7, false);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.VARCHAR);
        ps.setBoolean(10, false);
        ps.setNull(11, Types.NUMERIC);
        ps.setNull(12, Types.DOUBLE);

        if (bebida instanceof Cafe) {
            Cafe c = (Cafe) bebida;
            ps.setBoolean(5, c.isLlevaLeche());
            ps.setString(6, c.getTipoCafe());
            ps.setString(13, "cafe");
        } else if (bebida instanceof Te) {
            Te t = (Te) bebida;
            ps.setBoolean(7, t.isEsOrganico());
            ps.setString(8, t.getVariedad());
            ps.setString(13, "te");
        } else if (bebida instanceof JugoNatural) {
            JugoNatural j = (JugoNatural) bebida;
            ps.setString(9, j.getFruta());
            ps.setBoolean(10, j.isLlevaAzucar());
            ps.setInt(11, j.getFrutasPorVaso());
            ps.setDouble(12, j.getGramosAzucar());
            ps.setString(13, "jugo");
        } else {
            throw new SQLException("Tipo de bebida no soportado: " + bebida.getClass().getSimpleName());
        }
    }
}

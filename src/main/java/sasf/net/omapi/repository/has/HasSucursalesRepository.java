package sasf.net.omapi.repository.has;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasSucursales;

public interface HasSucursalesRepository extends JpaRepository<HasSucursales, Integer>  {

	@Query("SELECT h From HasSucursales h "
            + "WHERE h.codigoOmni=:codigoOmni"
			)
	public List<HasSucursales> buscarPorCodigoOmni(
            String codigoOmni
			);

}

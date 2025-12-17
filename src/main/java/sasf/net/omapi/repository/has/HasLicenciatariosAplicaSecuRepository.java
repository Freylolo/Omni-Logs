package sasf.net.omapi.repository.has;

import java.util.List;

import javax.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasLicenciatariosAplicaSecu;
import sasf.net.omapi.model.has.HasLicenciatariosAplicaSecuPK;

public interface HasLicenciatariosAplicaSecuRepository extends JpaRepository<HasLicenciatariosAplicaSecu, HasLicenciatariosAplicaSecuPK> {

	@Query("SELECT h FROM HasLicenciatariosAplicaSecu h "
			+ "where h.id.hasLicApAgeLicencCodigo=:licenciatario "
			+ "and h.id.hasLicApAgeAplicaCodigo=:aplicacion "
			+ "and h.id.codigo=:codigo ")
	@Lock(value = LockModeType.PESSIMISTIC_READ)
	public HasLicenciatariosAplicaSecu consultarPorSecuencia(@Param(value="licenciatario")Integer licenciatario,@Param(value="aplicacion") Integer aplicacion,@Param(value="codigo") Integer codigo);

	public List<HasLicenciatariosAplicaSecu> findByIdHasLicApAgeLicencCodigoAndEstadoOrEstado(Integer codigoLicenciatario, String estado, String estado2);

	@Query("SELECT h FROM HasLicenciatariosAplicaSecu h "
			+ "where h.id.hasLicApAgeLicencCodigo=:licenciatario "
			+ "and h.id.hasLicApAgeAplicaCodigo=:aplicacion "
			)
	public List<HasLicenciatariosAplicaSecu> buscarPorAplicacion(@Param("licenciatario")Integer licenciatario,@Param("aplicacion")Integer aplicacion);

	public List<HasLicenciatariosAplicaSecu> findByIdHasLicApAgeLicencCodigoAndIdHasLicApAgeAplicaCodigo(Integer licenciatario,Integer aplicacion);

}

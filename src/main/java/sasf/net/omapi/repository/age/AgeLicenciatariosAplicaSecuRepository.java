package sasf.net.omapi.repository.age;

import java.util.List;

import javax.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import sasf.net.omapi.model.age.AgeLicenciatariosAplicaSecu;
import sasf.net.omapi.model.age.AgeLicenciatariosAplicaSecuPK;

public interface AgeLicenciatariosAplicaSecuRepository extends JpaRepository<AgeLicenciatariosAplicaSecu, AgeLicenciatariosAplicaSecuPK>  {

	@Query("SELECT a FROM AgeLicenciatariosAplicaSecu a "
			+ "where a.id.ageLicApAgeLicencCodigo=:licenciatario "
			+ "and a.id.ageLicApAgeAplicaCodigo=:aplicacion "
			+ "and a.id.codigo=:codigo ")
	@Lock(value = LockModeType.PESSIMISTIC_READ)
	public AgeLicenciatariosAplicaSecu consultarPorSecuencia(Integer licenciatario, Integer aplicacion, Integer codigo);
	
	public List<AgeLicenciatariosAplicaSecu> findByIdAgeLicApAgeLicencCodigoAndEstadoOrEstadoOrderByIdCodigo(Integer codigoLicenciatario, String estado, String estado2);
}

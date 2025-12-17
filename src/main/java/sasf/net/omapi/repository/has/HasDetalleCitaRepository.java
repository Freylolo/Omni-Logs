package sasf.net.omapi.repository.has;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sasf.net.omapi.model.has.HasDetalleCita;
import sasf.net.omapi.model.has.HasDetalleCitaPK;

public interface HasDetalleCitaRepository extends JpaRepository<HasDetalleCita, HasDetalleCitaPK>  {


	@Query("SELECT c FROM HasDetalleCita c "
       + "WHERE c.id.ageLicencCodigo = :ageLicencCodigo "
       + "AND c.hasAgendasCodigo IN (:agendaList)")
	public List<HasDetalleCita> findByAgendas(
		@Param("ageLicencCodigo") Integer ageLicencCodigo,
		@Param("agendaList") List<Long> agendaList);

	@Query("SELECT c FROM HasDetalleCita c "
       + "WHERE (c.codigoCita = :codigoOmni) ")
	public List<HasDetalleCita> findByCodigoOmni(
		@Param("codigoOmni") Long codigoOmni
		);

}

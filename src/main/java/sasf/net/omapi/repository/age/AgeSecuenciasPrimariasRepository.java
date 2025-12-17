package sasf.net.omapi.repository.age;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sasf.net.omapi.model.age.AgeSecuenciasPrimaria;

public interface AgeSecuenciasPrimariasRepository extends JpaRepository<AgeSecuenciasPrimaria,Integer>{
	
	List<AgeSecuenciasPrimaria> findByEstadoOrEstadoOrderByCodigo(String estado, String estado2);
	
	/*@Override
	@Lock(value = LockModeType.PESSIMISTIC_READ)
	default Optional<AgeSecuenciasPrimaria> findById(Integer id) {
		return this.findById(id);
	}*/
}

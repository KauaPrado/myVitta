package estudo.api.myvitta.repository;

import estudo.api.myvitta.domain.document.Exame;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExameRepository extends MongoRepository<Exame, String> {
    List<Exame> findByPacienteId(Long pacienteId);
}
package hu.iskola.hibajegykezelo.repository;

import hu.iskola.hibajegykezelo.model.Hibajegy;

import java.util.List;
import java.util.Optional;

public interface HibajegyRepository {
    List<Hibajegy> findAll();
    Optional<Hibajegy> findById(int id);
    Hibajegy save(Hibajegy hibajegy);
}

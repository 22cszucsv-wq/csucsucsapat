package hu.iskola.hibajegykezelo.service;

import hu.iskola.hibajegykezelo.dto.UjHibajegyKerese;
import hu.iskola.hibajegykezelo.exception.ApiHiba;
import hu.iskola.hibajegykezelo.model.Allapot;
import hu.iskola.hibajegykezelo.model.Hibajegy;
import hu.iskola.hibajegykezelo.model.Kategoria;
import hu.iskola.hibajegykezelo.repository.InMemoryHibajegyRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HibajegyServiceTest {
    private HibajegyService service;

    @BeforeEach
    void setUp() {
        service = new HibajegyService(new InMemoryHibajegyRepository());
    }

    @Test
    void sikeresLetrehozasUjAllapottal() {
        UjHibajegyKerese keres = new UjHibajegyKerese();
        keres.setHelyszin("Gépterem, 5-ös gép");
        keres.setKategoria("SZOFTVER");
        keres.setLeiras("Indításkor bezárul az alkalmazás.");

        Hibajegy eredmeny = service.letrehoz(keres);

        assertTrue(eredmeny.getId() > 0);
        assertEquals(Allapot.UJ, eredmeny.getAllapot());
        assertEquals(Kategoria.SZOFTVER, eredmeny.getKategoria());
    }

    @Test
    void hibasAdatNemMentodikEl() {
        int darabEredetileg = service.osszesHibajegy().size();
        UjHibajegyKerese keres = new UjHibajegyKerese();
        keres.setHelyszin("Gépterem");
        keres.setKategoria("HARDVER");
        keres.setLeiras("Túl rövid");

        assertThrows(ApiHiba.class, () -> service.letrehoz(keres));
        assertEquals(darabEredetileg, service.osszesHibajegy().size());
    }

    @Test
    void szabalyosAllapotvaltas() {
        Hibajegy eredeti = service.osszesHibajegy().get(0);

        Hibajegy modositott = service.allapotValtas(eredeti.getId(), "FOLYAMATBAN");

        assertEquals(Allapot.FOLYAMATBAN, modositott.getAllapot());
    }

    @Test
    void tiltottAllapotvaltasNemModositjaAzAdatot() {
        Hibajegy eredeti = service.osszesHibajegy().get(0);
        Allapot regiAllapot = eredeti.getAllapot();

        assertThrows(ApiHiba.class,
                () -> service.allapotValtas(eredeti.getId(), "MEGOLDVA"));
        assertEquals(regiAllapot, eredeti.getAllapot());
    }
}

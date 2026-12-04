package hu.iskola.hibajegykezelo.model;

public class Hibajegy {
    private int id;
    private String helyszin;
    private Kategoria kategoria;
    private String leiras;
    private Allapot allapot;

    public Hibajegy() {
    }

    public Hibajegy(int id, String helyszin, Kategoria kategoria,
                    String leiras, Allapot allapot) {
        this.id = id;
        this.helyszin = helyszin;
        this.kategoria = kategoria;
        this.leiras = leiras;
        this.allapot = allapot;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getHelyszin() {
        return helyszin;
    }

    public void setHelyszin(String helyszin) {
        this.helyszin = helyszin;
    }

    public Kategoria getKategoria() {
        return kategoria;
    }

    public void setKategoria(Kategoria kategoria) {
        this.kategoria = kategoria;
    }

    public String getLeiras() {
        return leiras;
    }

    public void setLeiras(String leiras) {
        this.leiras = leiras;
    }

    public Allapot getAllapot() {
        return allapot;
    }

    public void setAllapot(Allapot allapot) {
        this.allapot = allapot;
    }
}

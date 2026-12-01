import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

public class LojaRestoranti3D extends JPanel implements ActionListener {

    public static final int GJERESIA = 1000;
    public static final int LARTESIA = 700;

    private Shtepia shtepia;
    private KuzhinaBotes kuzhina;
    private MenyjaGatimit menyjaGatimit;
    private BotaJashtme3D botaJashtme;
    private double buxheti;
    private int reputacioni = 100;
    private int klientetESherbyer = 0;

    // Stafi
    private boolean kaKamerier = false;
    private boolean kaKuzhinier = false;
    private double kamerieriX = -150, kamerieriZ = 350;
    private boolean kamerieriPoEcen = false;

    // Kamera First-Person (Sytë e Shefit)
    private double camX = 0;
    private double camZ = 180;
    private double camAngle = 0;

    // Duart dhe Soba
    private KuzhinaBotes.Pjata pjataNeDore = null;
    private boolean mbanPjateTePiste = false;
    private KuzhinaBotes.Pjata pjataNeSobe = null;
    private double progresiGatimit = 0;
    private boolean eDjegur = false;

    private List<Tavolina3D> tavolinat;
    private List<KlientNeLevizje> klientetNeLevizje; // Njerëzit që ecin jashtë/brenda!
    private List<TekstiEkrani> njoftimet;
    private Random random = new Random();
    private Timer timer;
    private long kohaFillimit = System.currentTimeMillis();

    private boolean ecPara, ecMbrapa, rrotulloMajtas, rrotulloDjathtas;
    private String mesazhi = "Shiko nga dera ose dil jashtë: klientët vijnë me makina e në këmbë!";

    public LojaRestoranti3D(Shtepia shtepia) {
        this.shtepia = shtepia;
        this.kuzhina = new KuzhinaBotes();
        this.menyjaGatimit = new MenyjaGatimit();
        this.botaJashtme = new BotaJashtme3D();
        this.buxheti = shtepia.getBuxhetiFillestar();

        setPreferredSize(new Dimension(GJERESIA, LARTESIA));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new KontrolluesiTastieres());
        addMouseListener(new KontrolluesiMausit());

        inicializoTavolinat();

        timer = new Timer(16, this);
        timer.start();
    }

    private void inicializoTavolinat() {
        tavolinat = new ArrayList<>();
        klientetNeLevizje = new ArrayList<>();
        njoftimet = new ArrayList<>();

        int hapura = shtepia.getTavolinatFillestare();
        tavolinat.add(new Tavolina3D(1, -220, 320, true, 0, 1));
        tavolinat.add(new Tavolina3D(2, 220, 320, true, 0, 1));
        tavolinat.add(new Tavolina3D(3, -220, 520, hapura >= 3, 50, 1));
        tavolinat.add(new Tavolina3D(4, 220, 520, false, 90, 1));
        tavolinat.add(new Tavolina3D(5, -220, 720, false, 140, 2));
        tavolinat.add(new Tavolina3D(6, 220, 720, false, 220, 3));

        // Klienti i parë vjen duke ecur nga dera!
        dergoKlientTeRiNgaJasht(-40, -20);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (!menyjaGatimit.eshteEHapur()) {
            perditesoKameren();
        }
        perditesoSoben();
        perditesoKamerierin();
        perditesoBotenDheKlientet();
        njoftimet.removeIf(n -> { n.y -= 0.8; n.jeta--; return n.jeta <= 0; });

        repaint();
    }

    private void perditesoKameren() {
        double shpejtesiaRrotullimit = 0.042;
        if (rrotulloMajtas) camAngle -= shpejtesiaRrotullimit;
        if (rrotulloDjathtas) camAngle += shpejtesiaRrotullimit;

        double shpejtesiaEcja = 4.4;
        double dirX = Math.sin(camAngle);
        double dirZ = Math.cos(camAngle);

        double nextX = camX;
        double nextZ = camZ;

        if (ecPara) {
            nextX += dirX * shpejtesiaEcja;
            nextZ += dirZ * shpejtesiaEcja;
        }
        if (ecMbrapa) {
            nextX -= dirX * shpejtesiaEcja;
            nextZ -= dirZ * shpejtesiaEcja;
        }

        double maxZ = (shtepia.getNiveliZgjerimit() == 1) ? 620 : 830;

        // Kufijtë e mureve: mund të dalësh jashtë deri në z = -120, por te muri z = 40 kalon vetëm nga dera (-55 deri +55)!
        boolean poKalonMurinEHyrjes = (camZ >= 40 && nextZ < 40) || (camZ < 40 && nextZ >= 40);
        if (poKalonMurinEHyrjes && Math.abs(nextX) > 55) {
            nextZ = camZ; // Nuk kalon dot përmes murit anësor, duhet të kalojë nga dera!
        }

        camX = Math.max(-350, Math.min(350, nextX));
        camZ = Math.max(-120, Math.min(maxZ, nextZ));
    }

    private void perditesoSoben() {
        if (pjataNeSobe != null && !eDjegur) {
            double shpejtesia = kaKuzhinier ? 0.9 : 0.55;
            progresiGatimit += shpejtesia;

            if (!kaKuzhinier && progresiGatimit >= 165) {
                eDjegur = true;
                mesazhi = "KUJDES! Ushqimi u dogj në sobë! Merre [SPACE] dhe hidhe në Kosh!";
            }
        }
    }

    private void perditesoKamerierin() {
        kamerieriPoEcen = false;
        if (!kaKamerier) return;

        Tavolina3D synimi = null;
        for (Tavolina3D t : tavolinat) {
            if (t.eHapur && (t.kaPjateTePiste || t.kaKlient)) {
                synimi = t;
                break;
            }
        }

        if (synimi != null) {
            double dx = synimi.x - kamerieriX;
            double dz = (synimi.z - 45) - kamerieriZ;
            double dist = Math.hypot(dx, dz);

            if (dist > 20) {
                kamerieriX += (dx / dist) * 2.5;
                kamerieriZ += (dz / dist) * 2.5;
                kamerieriPoEcen = true;
            } else {
                if (synimi.kaPjateTePiste) {
                    synimi.kaPjateTePiste = false;
                    mesazhi = "Kamerieri pastroi Tavolinën #" + synimi.id + "!";
                } else if (synimi.kaKlient) {
                    perfundoSherbimin(synimi, true);
                }
            }
        }
    }

    private void perditesoBotenDheKlientet() {
        // Gjej nëse ka tavolinë të lirë
        Tavolina3D tavolineELire = gjejTavolineTeLire();

        // 1. Përditëso trafikun e makinave jashtë
        boolean zbritiNgaMakina = botaJashtme.perditeso(tavolineELire != null);
        if (zbritiNgaMakina && tavolineELire != null) {
            dergoKlientTeRiNgaJasht(0, -135); // Zbret te makina në rrugë dhe ecën drejt derës!
            mesazhi = "Një klient zbriti nga makina jashtë dhe po hyn në restorant!";
        }

        // 2. Klientë që vijnë në këmbë nga trotuari
        if (tavolineELire != null && random.nextInt(320) == 0) {
            double startX = random.nextBoolean() ? -420 : 420;
            dergoKlientTeRiNgaJasht(startX, -55);
        }

        // 3. Lëvizja e klientëve që ecin drejt tavolinës ose dalin jashtë
        klientetNeLevizje.removeIf(k -> {
            double targetX, targetZ;

            if (k.poHyn) {
                if (k.z < 55) {
                    // Hapi 1: Shko te dera (0, 60)
                    targetX = 0;
                    targetZ = 60;
                } else {
                    // Hapi 2: Shko te tavolina e rezervuar
                    targetX = k.tavolinaSynim.x;
                    targetZ = k.tavolinaSynim.z - 40;
                }

                double dx = targetX - k.x;
                double dz = targetZ - k.z;
                double dist = Math.hypot(dx, dz);

                if (dist > 12) {
                    k.x += (dx / dist) * 2.2;
                    k.z += (dz / dist) * 2.2;
                    return false;
                } else if (k.z >= 55) {
                    // Mbërriti te tavolina dhe ulet!
                    k.tavolinaSynim.ulKlient(kuzhina.merrPorosiTeRastit(), k.bluza, k.pantallona, k.lekura);
                    k.tavolinaSynim.eshteERezervuar = false;
                    return true; // Hiqe nga lista e ecjes sepse tani është ulur
                }
                return false;
            } else {
                // Klienti po DEL jashtë nga restoranti!
                if (k.z > 30) {
                    targetX = 0;
                    targetZ = 25;
                } else {
                    targetX = 550;
                    targetZ = -60;
                }

                double dx = targetX - k.x;
                double dz = targetZ - k.z;
                double dist = Math.hypot(dx, dz);

                if (dist > 15) {
                    k.x += (dx / dist) * 2.4;
                    k.z += (dz / dist) * 2.4;
                    return false;
                }
                return true; // U largua në rrugë
            }
        });

        // 4. Kontrollo durimin e klientëve të ulur
        for (Tavolina3D t : tavolinat) {
            if (t.eHapur && t.kaKlient) {
                t.durimi -= 0.016;
                if (t.durimi <= 0) {
                    reputacioni = Math.max(0, reputacioni - 5);
                    t.kaKlient = false;
                    // Klienti ngrihet dhe del jashtë nga dera!
                    klientetNeLevizje.add(new KlientNeLevizje(t.x, t.z - 35, null, false, t.ngjyraBluzes, t.ngjyraPantallonave, t.ngjyraLekures));
                    mesazhi = "Myshteria te Tavolina #" + t.id + " u ngrit dhe doli jashtë!";
                }
            }
        }
    }

    private Tavolina3D gjejTavolineTeLire() {
        for (Tavolina3D t : tavolinat) {
            if (t.eHapur && !t.kaKlient && !t.kaPjateTePiste && !t.eshteERezervuar) {
                return t;
            }
        }
        return null;
    }

    private void dergoKlientTeRiNgaJasht(double startX, double startZ) {
        Tavolina3D t = gjejTavolineTeLire();
        if (t == null) return;

        t.eshteERezervuar = true;
        Color bluza = Tavolina3D.BLUZAT[random.nextInt(Tavolina3D.BLUZAT.length)];
        Color pant = Tavolina3D.PANTALLONAT[random.nextInt(Tavolina3D.PANTALLONAT.length)];
        Color lek = Tavolina3D.LEKURAT[random.nextInt(Tavolina3D.LEKURAT.length)];

        klientetNeLevizje.add(new KlientNeLevizje(startX, startZ, t, true, bluza, pant, lek));
    }

    private void filloGatiminEPjates(KuzhinaBotes.Pjata p) {
        if (p != null) {
            this.pjataNeSobe = p;
            this.progresiGatimit = 0;
            this.eDjegur = false;
            this.mesazhi = "Po gatuhet " + p.emri + "... Prit derisa shiriti të bëhet JESHIL!";
        }
    }

    private boolean poShikonObjektin(double objX, double objZ, double rrezjaMax) {
        double dx = objX - camX;
        double dz = objZ - camZ;
        double distanca = Math.hypot(dx, dz);
        if (distanca > rrezjaMax) return false;

        double kendiObjektit = Math.atan2(dx, dz);
        double diferenca = Math.atan2(Math.sin(kendiObjektit - camAngle), Math.cos(kendiObjektit - camAngle));
        return Math.abs(diferenca) < 0.42;
    }

    private void ndervepro() {
        // 1. KOSHI I PLEHRAVE
        if (poShikonObjektin(-160, 600, 175)) {
            if (mbanPjateTePiste || eDjegur || pjataNeDore != null) {
                mbanPjateTePiste = false;
                pjataNeDore = null;
                eDjegur = false;
                mesazhi = "U hodh në Kosh! Duart e tua janë të pastra.";
                njoftimet.add(new TekstiEkrani("U pastrua!", GJERESIA / 2, LARTESIA / 2 - 40, Color.LIGHT_GRAY));
            } else {
                mesazhi = "Koshi i plehrave: hidh këtu pjatat e pista ose ushqimin e djegur.";
            }
            return;
        }

        // 2. SOBA E GATIMIT
        if (poShikonObjektin(40, 600, 190)) {
            if (mbanPjateTePiste) {
                mesazhi = "Ke pjatë të pistë në dorë! Kthehu te Koshi (majtas sobës) dhe hidhe!";
                return;
            }

            if (pjataNeSobe == null && pjataNeDore == null) {
                menyjaGatimit.hap(kuzhina.merrMenyneAktive());
                ecPara = ecMbrapa = rrotulloMajtas = rrotulloDjathtas = false;
            } else if (pjataNeSobe != null) {
                if (eDjegur) {
                    pjataNeDore = pjataNeSobe;
                    pjataNeSobe = null;
                    mesazhi = "Morë ushqimin e djegur! Hidhe te Koshi (majtas)!";
                } else if (progresiGatimit >= 100) {
                    pjataNeDore = pjataNeSobe;
                    pjataNeSobe = null;
                    progresiGatimit = 0;
                    mesazhi = "Gati! Kthehu dhe dërgoje " + pjataNeDore.emri + " te klienti!";
                } else {
                    mesazhi = "Ende po piqet (" + (int) progresiGatimit + "%)! Prit pak!";
                }
            } else {
                mesazhi = "Ke tashmë " + pjataNeDore.emri + " në dorë!";
            }
            return;
        }

        // 3. TAVOLINAT 3D
        for (Tavolina3D t : tavolinat) {
            if (poShikonObjektin(t.x, t.z, 185)) {
                if (!t.eHapur) {
                    if (shtepia.getNiveliZgjerimit() < t.niveliKerkuesShtepise) {
                        mesazhi = "Zgjero Shtëpinë në Nivelin " + t.niveliKerkuesShtepise + " [Tasti 4] për këtë tavolinë!";
                    } else if (buxheti >= t.cmimiNdertimit) {
                        buxheti -= t.cmimiNdertimit;
                        t.eHapur = true;
                        mesazhi = "Ndërtove Tavolinën #" + t.id + "!";
                    } else {
                        mesazhi = "Duhen €" + (int) t.cmimiNdertimit + " për Tavolinën #" + t.id + "!";
                    }
                } else if (t.kaPjateTePiste) {
                    if (pjataNeDore == null && !mbanPjateTePiste) {
                        t.kaPjateTePiste = false;
                        mbanPjateTePiste = true;
                        mesazhi = "Morë pjatën e pistë! Shko te Koshi dhe hidhe!";
                    } else {
                        mesazhi = "Duart i ke të zëna!";
                    }
                } else if (t.kaKlient) {
                    if (eDjegur) {
                        mesazhi = "Nuk mund t'i shërbesh ushqim të djegur klientit!";
                    } else if (pjataNeDore != null && pjataNeDore.emri.equals(t.porosia.emri)) {
                        perfundoSherbimin(t, false);
                        pjataNeDore = null;
                    } else if (pjataNeDore != null) {
                        mesazhi = "Gabim! Klienti kërkon " + t.porosia.emri + ", jo " + pjataNeDore.emri + "!";
                    } else {
                        mesazhi = "Klienti kërkon " + t.porosia.emri + "! Shko te Soba dhe gatuaje!";
                    }
                }
                return;
            }
        }
    }

    private void perfundoSherbimin(Tavolina3D t, boolean ngaKamerieri) {
        double bonusiKuzhinierit = kaKuzhinier ? 4.00 : 0.0;
        double fitimi = t.porosia.merrFitiminNeto() + shtepia.getBonusiFitimit() + bonusiKuzhinierit;

        buxheti += fitimi;
        klientetESherbyer++;
        reputacioni = Math.min(100, reputacioni + 3);
        t.kaKlient = false;
        t.kaPjateTePiste = true;

        // Klienti ngrihet i kënaqur dhe ecën jashtë drejt rrugës!
        klientetNeLevizje.add(new KlientNeLevizje(t.x, t.z - 35, null, false, t.ngjyraBluzes, t.ngjyraPantallonave, t.ngjyraLekures));

        String kush = ngaKamerieri ? "Kamerieri shërbeu" : "Ti shërbeve";
        mesazhi = String.format("%s %s! Fitimi: +€%.2f", kush, t.porosia.emri, fitimi);
        njoftimet.add(new TekstiEkrani(String.format("+€%.2f", fitimi), GJERESIA / 2, LARTESIA / 2 - 50, new Color(80, 255, 100)));
    }

    // ==================== VIZATIMI I BOTËS 3D ====================

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        long koha = System.currentTimeMillis() - kohaFillimit;
        double maxZ = (shtepia.getNiveliZgjerimit() == 1) ? 650 : 860;

        // 1. Bota e Jashtme (Qielli, Rruga, Trotuari, Makinat 3D, Pemët)
        botaJashtme.vizatoBotenJashtme(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle);

        // 2. Dyshemeja dhe Tavani brenda Restorantit
        Objektet3D.vizatoDyshemeDheTavanBrendshem(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, maxZ, shtepia.getNgjyraMurit(), shtepia.getNgjyraDyshemese());

        // 3. Muret 3D + Muri i Hyrjes me Derë të Hapur
        Objektet3D.vizatoMurMeDritare(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, -380, 40, -380, maxZ, shtepia.getNgjyraMurit(), true);
        Objektet3D.vizatoMurMeDritare(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, 380, 40, 380, maxZ, shtepia.getNgjyraMurit(), true);
        Objektet3D.vizatoMurMeDritare(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, -380, maxZ, 380, maxZ, shtepia.getNgjyraMurit().brighter(), false);
        Objektet3D.vizatoMurinEHyrjesMeDere(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, shtepia.getNgjyraMurit().brighter());

        // 4. Mblidh objektet dhe personazhet dhe rendit nga më i largëti te më i afërti
        List<ObjektSkena> objektet = new ArrayList<>();
        objektet.add(new ObjektSkena(40, 600, "SOBA", null, null));
        objektet.add(new ObjektSkena(-160, 600, "KOSHI", null, null));

        if (kaKuzhinier) objektet.add(new ObjektSkena(40, 650, "KUZHINIERI", null, null));
        if (kaKamerier) objektet.add(new ObjektSkena(kamerieriX, kamerieriZ, "KAMERIERI", null, null));

        for (Tavolina3D t : tavolinat) {
            objektet.add(new ObjektSkena(t.x, t.z, "TAVOLINA", t, null));
        }

        for (KlientNeLevizje k : klientetNeLevizje) {
            objektet.add(new ObjektSkena(k.x, k.z, "KLIENT_ECJE", null, k));
        }

        objektet.sort(Comparator.comparingDouble(o -> -Objektet3D.neKamer(o.x, o.z, camX, camZ, camAngle)[1]));

        for (ObjektSkena obj : objektet) {
            double[] camPos = Objektet3D.neKamer(obj.x, obj.z, camX, camZ, camAngle);
            if (camPos[1] <= 20) continue;

            switch (obj.tipi) {
                case "SOBA":
                    Objektet3D.vizatoSobeReale(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, obj.x, obj.z, pjataNeSobe != null, progresiGatimit, eDjegur, koha);
                    break;
                case "KOSHI":
                    Objektet3D.vizatoKoshReal(g2d, GJERESIA, LARTESIA, camX, camZ, camAngle, obj.x, obj.z);
                    break;
                case "KUZHINIERI":
                    Objektet3D.vizatoNjeriReal(g2d, GJERESIA, LARTESIA, camPos[0], camPos[1], Color.WHITE, new Color(35, 35, 45), new Color(255, 195, 150), true, false, "Kuzhinieri", koha, false);
                    break;
                case "KAMERIERI":
                    Objektet3D.vizatoNjeriReal(g2d, GJERESIA, LARTESIA, camPos[0], camPos[1], new Color(30, 120, 210), new Color(25, 25, 35), new Color(245, 190, 145), false, false, "Kamerieri", koha, kamerieriPoEcen);
                    break;
                case "KLIENT_ECJE":
                    Objektet3D.vizatoNjeriReal(g2d, GJERESIA, LARTESIA, camPos[0], camPos[1], obj.klient.bluza, obj.klient.pantallona, obj.klient.lekura, false, false, "", koha, true);
                    break;
                case "TAVOLINA":
                    vizatoTavolineMeKlient(g2d, obj.tavolina, camPos[0], camPos[1], koha);
                    break;
            }
        }

        // 5. Duart e Shefit dhe Kryqi
        vizatoDuartEShefit(g2d, koha);
        g2d.setColor(new Color(255, 255, 255, 210));
        g2d.fillRect(GJERESIA / 2 - 10, LARTESIA / 2 - 1, 20, 2);
        g2d.fillRect(GJERESIA / 2 - 1, LARTESIA / 2 - 10, 2, 20);

        for (TekstiEkrani n : njoftimet) {
            g2d.setColor(n.ngjyra);
            g2d.setFont(new Font("Arial", Font.BOLD, 18));
            g2d.drawString(n.teksti, n.x - 30, n.y);
        }

        vizatoHUD(g2d);
        Minimap3D.vizato(g2d, GJERESIA, camX, camZ, camAngle, kaKamerier, kamerieriX, kamerieriZ, tavolinat, maxZ);
        menyjaGatimit.vizato(g2d, GJERESIA, LARTESIA);
    }

    private void vizatoTavolineMeKlient(Graphics2D g, Tavolina3D t, double rx, double rz, long koha) {
        Point baza = Objektet3D.projekto(rx, -95, rz, GJERESIA, LARTESIA);
        double shkalla = 520.0 / rz;
        int w = (int) (105 * shkalla);
        int h = (int) (50 * shkalla);

        if (!t.eHapur) {
            boolean mundTeHapet = shtepia.getNiveliZgjerimit() >= t.niveliKerkuesShtepise;
            g.setColor(mundTeHapet ? new Color(255, 215, 0, 95) : new Color(150, 150, 150, 70));
            g.fillOval(baza.x - w / 2, baza.y - h / 3, w, h / 2);
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            String txt = mundTeHapet ? "Ndërto (€" + (int) t.cmimiNdertimit + ") [SPACE]" : "Shtëpia Nv." + t.niveliKerkuesShtepise;
            g.drawString(txt, baza.x - w / 2, baza.y - 10);
            return;
        }

        if (t.kaKlient) {
            double[] camKlienti = Objektet3D.neKamer(t.x, t.z + 30, camX, camZ, camAngle);
            if (camKlienti[1] > 15) {
                boolean iMerzitur = t.durimi < 9.0;
                Objektet3D.vizatoNjeriReal(g, GJERESIA, LARTESIA, camKlienti[0], camKlienti[1],
                        t.ngjyraBluzes, t.ngjyraPantallonave, t.ngjyraLekures, false, iMerzitur, "", koha, false);
            }
        }

        Objektet3D.vizatoTavolineReale(g, GJERESIA, LARTESIA, camX, camZ, camAngle, t.x, t.z, t.kaPjateTePiste);

        if (t.kaKlient) {
            int lartesiaKokes = (int) (138 * shkalla);
            int boxW = Math.max(120, (int) (145 * 320 / rz));
            int boxY = baza.y - lartesiaKokes - 45;

            g.setColor(new Color(15, 15, 22, 220));
            g.fillRoundRect(baza.x - boxW / 2, boxY, boxW, 36, 10, 10);
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 12));
            g.drawString(t.porosia.emri, baza.x - boxW / 2 + 8, boxY + 16);

            g.setColor(Color.RED);
            g.fillRect(baza.x - boxW / 2 + 8, boxY + 24, boxW - 16, 5);
            g.setColor(Color.GREEN);
            int durW = (int) ((boxW - 16) * (t.durimi / t.durimiMax));
            g.fillRect(baza.x - boxW / 2 + 8, boxY + 24, Math.max(0, durW), 5);
        }
    }

    private void vizatoDuartEShefit(Graphics2D g, long koha) {
        int lekundja = (ecPara || ecMbrapa) ? (int) (Math.sin(koha / 95.0) * 8) : 0;
        int hy = LARTESIA - 125 + lekundja;

        g.setColor(Color.WHITE);
        g.fillPolygon(
                new int[]{GJERESIA - 185, GJERESIA - 75, GJERESIA - 15, GJERESIA - 135},
                new int[]{hy + 32, hy + 12, LARTESIA + 20, LARTESIA + 20},
                4
        );
        g.setColor(Color.LIGHT_GRAY);
        g.drawLine(GJERESIA - 185, hy + 32, GJERESIA - 135, LARTESIA + 20);

        g.setColor(new Color(245, 195, 150));
        g.fillOval(GJERESIA - 215, hy + 10, 46, 38);

        if (pjataNeDore != null) {
            Objektet3D.vizatoUshqiminNeDore(g, GJERESIA - 210, hy + 8, pjataNeDore.emri, eDjegur);
            g.setColor(eDjegur ? Color.RED : Color.CYAN);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(eDjegur ? "USHQIM I DJEGUR!" : "Mban: " + pjataNeDore.emri, GJERESIA - 280, hy - 25);
        } else if (mbanPjateTePiste) {
            g.setColor(new Color(140, 110, 80));
            g.fillOval(GJERESIA - 265, hy - 8, 110, 34);
            g.setColor(Color.ORANGE);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString("Mban: Pjatë të Pistë!", GJERESIA - 280, hy - 25);
        }
    }

    private void vizatoHUD(Graphics2D g) {
        g.setColor(new Color(15, 15, 22, 230));
        g.fillRect(0, 0, GJERESIA, 55);

        g.setColor(new Color(90, 245, 110));
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString(String.format("Paratë: €%.2f", buxheti), 15, 24);

        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.drawString("Reputacioni: " + reputacioni + "% | Shërbyer: " + klientetESherbyer, 15, 45);

        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.setColor(kaKamerier ? Color.GRAY : Color.CYAN);
        g.drawString(kaKamerier ? "[1] Kamerieri: AKTIV" : "[1] Kamerier (€90)", 320, 22);

        g.setColor(kaKuzhinier ? Color.GRAY : Color.ORANGE);
        g.drawString(kaKuzhinier ? "[2] Kuzhinieri: AKTIV" : "[2] Kuzhinier (€130)", 320, 44);

        double kostoKuzhina = kuzhina.merrKostonEKuzhinesTjeter();
        g.setColor(kostoKuzhina == 0 ? Color.GRAY : new Color(255, 140, 255));
        g.drawString("[3] " + kuzhina.merrEmrinEKuzhinesTjeter(), 520, 22);

        double kostoShtepia = shtepia.merrKostonEZgjerimit();
        g.setColor(kostoShtepia == 0 ? Color.GRAY : new Color(120, 255, 200));
        String txtShtepia = (kostoShtepia == 0) ? "Shtëpia Maksimale (Nv.3)" : String.format("[4] Zgjero Shtëpinë (€%.0f)", kostoShtepia);
        g.drawString(txtShtepia, 520, 44);

        g.setColor(new Color(15, 15, 22, 230));
        g.fillRect(0, LARTESIA - 40, GJERESIA, 40);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.drawString(mesazhi, 20, LARTESIA - 15);
    }

    // ==================== KLASAT NDIHMËSE ====================

    private static class ObjektSkena {
        double x, z;
        String tipi;
        Tavolina3D tavolina;
        KlientNeLevizje klient;
        public ObjektSkena(double x, double z, String tipi, Tavolina3D t, KlientNeLevizje k) {
            this.x = x; this.z = z; this.tipi = tipi; this.tavolina = t; this.klient = k;
        }
    }

    private static class KlientNeLevizje {
        double x, z;
        Tavolina3D tavolinaSynim;
        boolean poHyn;
        Color bluza, pantallona, lekura;

        public KlientNeLevizje(double x, double z, Tavolina3D t, boolean poHyn, Color b, Color p, Color l) {
            this.x = x; this.z = z; this.tavolinaSynim = t; this.poHyn = poHyn;
            this.bluza = b; this.pantallona = p; this.lekura = l;
        }
    }

    public static class Tavolina3D {
        public int id, niveliKerkuesShtepise;
        public double x, z, cmimiNdertimit;
        public boolean eHapur, kaKlient = false, kaPjateTePiste = false, eshteERezervuar = false;
        public KuzhinaBotes.Pjata porosia;
        public double durimi = 0, durimiMax = 32;
        public Color ngjyraBluzes, ngjyraPantallonave, ngjyraLekures;

        public static final Color[] BLUZAT = {
            new Color(210, 50, 70), new Color(40, 140, 220), new Color(60, 180, 90),
            new Color(230, 150, 30), new Color(150, 70, 200), new Color(240, 240, 240)
        };
        public static final Color[] PANTALLONAT = {
            new Color(30, 40, 70), new Color(45, 45, 50), new Color(90, 70, 50)
        };
        public static final Color[] LEKURAT = {
            new Color(255, 215, 180), new Color(235, 185, 140), new Color(195, 140, 95), new Color(130, 85, 55)
        };

        public Tavolina3D(int id, double x, double z, boolean eHapur, double cmimi, int niveliShtepise) {
            this.id = id; this.x = x; this.z = z;
            this.eHapur = eHapur; this.cmimiNdertimit = cmimi;
            this.niveliKerkuesShtepise = niveliShtepise;
        }

        public void ulKlient(KuzhinaBotes.Pjata p, Color b, Color pant, Color lek) {
            this.kaKlient = true;
            this.porosia = p;
            this.durimiMax = 32;
            this.durimi = 32;
            this.ngjyraBluzes = b;
            this.ngjyraPantallonave = pant;
            this.ngjyraLekures = lek;
        }
    }

    private static class TekstiEkrani {
        String teksti; int x, y, jeta = 60; Color ngjyra;
        public TekstiEkrani(String t, int x, int y, Color c) { teksti = t; this.x = x; this.y = y; ngjyra = c; }
    }

    private class KontrolluesiMausit extends MouseAdapter {
        @Override
        public void mousePressed(MouseEvent e) {
            if (menyjaGatimit.eshteEHapur()) {
                KuzhinaBotes.Pjata zgjedhja = menyjaGatimit.zgjidhMeKlikim(e.getX(), e.getY(), GJERESIA, LARTESIA);
                if (zgjedhja != null) filloGatiminEPjates(zgjedhja);
            }
        }
    }

    private class KontrolluesiTastieres extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int k = e.getKeyCode();

            if (menyjaGatimit.eshteEHapur()) {
                if (k == KeyEvent.VK_ESCAPE) menyjaGatimit.mbyll();
                else if (k >= KeyEvent.VK_1 && k <= KeyEvent.VK_4) {
                    KuzhinaBotes.Pjata zgjedhja = menyjaGatimit.zgjidhMeNumer(k - KeyEvent.VK_1);
                    if (zgjedhja != null) filloGatiminEPjates(zgjedhja);
                }
                return;
            }

            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) ecPara = true;
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) ecMbrapa = true;
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) rrotulloMajtas = true;
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) rrotulloDjathtas = true;
            if (k == KeyEvent.VK_SPACE || k == KeyEvent.VK_E) ndervepro();

            if (k == KeyEvent.VK_1 && !kaKamerier) {
                if (buxheti >= 90) { buxheti -= 90; kaKamerier = true; mesazhi = "Punësove Kamerierin!"; }
                else mesazhi = "Duhen €90 për Kamerierin!";
            }
            if (k == KeyEvent.VK_2 && !kaKuzhinier) {
                if (buxheti >= 130) { buxheti -= 130; kaKuzhinier = true; mesazhi = "Punësove Kuzhinierin!"; }
                else mesazhi = "Duhen €130 për Kuzhinierin!";
            }
            if (k == KeyEvent.VK_3) {
                double kosto = kuzhina.merrKostonEKuzhinesTjeter();
                if (kosto > 0 && buxheti >= kosto) {
                    buxheti -= kosto;
                    kuzhina.zhbllokoKuzhinenTjeter();
                    mesazhi = "Zhbllokove kuzhinën e re!";
                } else if (kosto > 0) mesazhi = "Duhen €" + (int) kosto;
            }
            if (k == KeyEvent.VK_4) {
                double kosto = shtepia.merrKostonEZgjerimit();
                if (kosto > 0 && buxheti >= kosto) {
                    buxheti -= kosto;
                    shtepia.zgjeroShtepine();
                    mesazhi = "Shtëpia u zgjerua në Nivelin " + shtepia.getNiveliZgjerimit() + "!";
                } else if (kosto > 0) mesazhi = "Duhen €" + (int) kosto;
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            int k = e.getKeyCode();
            if (k == KeyEvent.VK_W || k == KeyEvent.VK_UP) ecPara = false;
            if (k == KeyEvent.VK_S || k == KeyEvent.VK_DOWN) ecMbrapa = false;
            if (k == KeyEvent.VK_A || k == KeyEvent.VK_LEFT) rrotulloMajtas = false;
            if (k == KeyEvent.VK_D || k == KeyEvent.VK_RIGHT) rrotulloDjathtas = false;
        }
    }
}
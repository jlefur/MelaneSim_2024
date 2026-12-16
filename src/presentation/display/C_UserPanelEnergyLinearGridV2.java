package presentation.display;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleSupplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.Timer;

import data.C_Parameters;
import data.constants.rodents.I_ConstantImagesNames;
import melanesim.protocol.A_Protocol;
import thing.I_MarineActor.DriverType;

/** Version 2 du contrôle des poids énergétiques : sliders horizontaux
 * Copie de C_UserPanelEnergyLinearGrid dont on n'a gardé que la version horizontale.
 * @author Dan Moulinie MIAGE 12.2026 */
public class C_UserPanelEnergyLinearGridV2 extends JPanel implements I_ConstantImagesNames {

	private static final long serialVersionUID = 1L;
	// ---- Réglages linéaires ----
	private static final double MIN = 0.25, MAX = 10.00;
	private static final File CSV_FILE = new File("energy_scales.csv");
	/** Couleurs des curseurs (une par canal) */
	private static final Color[] SLIDER_COLORS = {new Color(61,175,85),new Color(59,142,206),new Color(103,88,230),
	        new Color(241,79,107),new Color(240,150,40)};
	/** Largeur (px) des sliders : préférée / minimale */
	private static final int SLIDER_WIDTH = 220, SLIDER_MIN_WIDTH = 120;
	/** Taille (px) des icônes des canaux */
	private static final int ICON_SIZE = 56;
	private static final double EPS = 1e-6;

	private final DecimalFormat df = new DecimalFormat("0.00");
	private final Timer debounce = new Timer(200,e->applyToParametersAndSave());
	private boolean live = true;
	private boolean syncing = false;
	/** Dernière valeur appliquée par canal, pour ne journaliser que les changements */
	private final Map<String,Double> lastApplied = new HashMap<>();

	// Un "canal" = 1 slider + 1 spinner + liaison getter/setter vers C_Parameters
	private static class Channel {
		final String id; // clé CSV: ex "chl"
		final String label; // titre visible: ex "chlorophyll"
		final String icon;
		final DoubleSupplier get; // lit C_Parameters
		final DoubleConsumer set; // écrit C_Parameters
		JSlider slider;
		JSpinner spinner;

		Channel(String id,String label,String icon,DoubleSupplier get,DoubleConsumer set) {
			this.id = id;
			this.label = label;
			this.icon = icon;
			this.get = get;
			this.set = set;
		}
	}

	private final List<Channel> channels = Arrays.asList(//
	        new Channel("par","particle",PARTICLE_ICON,()->C_Parameters.getMultiplier(DriverType.PARTICLES),
	                v->C_Parameters.setMultiplier(DriverType.PARTICLES,v)), //
	        new Channel("chl","chlorophyll",CHLOROPHYLL_ICON,()->C_Parameters.getMultiplier(DriverType.PLANKTON),
	                v->C_Parameters.setMultiplier(DriverType.PLANKTON,v)),//
	        new Channel("nec","necton",NEKTON_ICON,()->C_Parameters.getMultiplier(DriverType.NEKTON),v->C_Parameters
	                .setMultiplier(DriverType.NEKTON,v)),//
	        new Channel("shi","ship",SHIP_ICON,()->C_Parameters.getMultiplier(DriverType.SHIP),v->C_Parameters
	                .setMultiplier(DriverType.SHIP,v)),//
	        new Channel("wha","whale",WHALE_ICON,()->C_Parameters.getMultiplier(DriverType.WHALE),v->C_Parameters
	                .setMultiplier(DriverType.WHALE,v)));//
	//
	// CONSTRUCTOR
	//
	public C_UserPanelEnergyLinearGridV2() {
		super(new BorderLayout(4,4));
		setBorder(BorderFactory.createTitledBorder("Marine Energy Control ("+MIN+"× → "+MAX+"×)"));

		// --- Barre d'actions ---
		JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT,4,2));
		JCheckBox cbLive = new JCheckBox("Appliquer en direct (Live)");
		cbLive.setSelected(live);
		cbLive.addActionListener(e->live = cbLive.isSelected());
		JButton btnApply = new JButton("Appliquer maintenant");
		btnApply.addActionListener(e->applyToParametersAndSave());
		JButton btnReset = new JButton("Reset 1.00×");
		btnReset.addActionListener(e->{
			setAllTo(1.0);
			applyToParametersAndSave();
		});
		JButton btnLoad = new JButton("Recharger CSV");
		btnLoad.addActionListener(e->{
			loadCSV();
			applyToParameters();
		});
		// case à cocher sur une ligne, boutons compacts sur la suivante
		actions.add(cbLive);
		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT,4,2));
		for(JButton b:new JButton[]{btnApply,btnReset,btnLoad}){
			b.setMargin(new Insets(2,6,2,6));
			buttons.add(b);
		}
		JPanel top = new JPanel(new GridLayout(2,1));
		top.add(actions);
		top.add(buttons);
		add(top,BorderLayout.NORTH);

		// --- Une ligne par canal ---
		JPanel rows = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.gridx = 0;
		c.weightx = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.insets = new Insets(2,6,2,6);
		for(int i = 0;i<channels.size();i++)
			rows.add(buildRow(channels.get(i),SLIDER_COLORS[i%SLIDER_COLORS.length]),c);
		add(rows,BorderLayout.CENTER);

		debounce.setRepeats(false);

		if(!loadCSV()){
			for(Channel ch:channels) setUI(ch,safe(ch.get.getAsDouble()));
			saveCSV();
		}
		for(Channel ch:channels)
			lastApplied.put(ch.id,((Number)ch.spinner.getValue()).doubleValue());
	}

	// ---------- Construction d'une "ligne" ----------
	private JPanel buildRow(Channel ch, Color color) {
		JPanel presets = createControls(ch);

		JLabel icon = new JLabel(loadIconFromFile(ch.icon,ICON_SIZE));
		icon.setBorder(BorderFactory.createLineBorder(new Color(190,190,190)));
		String name = ch.label.substring(0,1).toUpperCase(Locale.ROOT)+ch.label.substring(1);
		JLabel lbl = new JLabel(name);
		lbl.setFont(lbl.getFont().deriveFont(Font.PLAIN,16f));
		ch.slider.setUI(new C_FlatSliderUI(ch.slider,color));
		ch.slider.setToolTipText(ch.label);

		JPanel row = new JPanel(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		// icône sur les 3 lignes
		c.gridx = 0;
		c.gridy = 0;
		c.gridheight = 3;
		c.insets = new Insets(0,0,0,10);
		row.add(icon,c);
		c.gridheight = 1;
		c.insets = new Insets(0,0,0,0);
		// nom
		c.gridx = 1;
		c.gridwidth = 2;
		c.anchor = GridBagConstraints.WEST;
		row.add(lbl,c);
		// slider : largeur fixe (rétrécit jusqu'à SLIDER_MIN_WIDTH si le panneau est étroit)
		ch.slider.setPreferredSize(new Dimension(SLIDER_WIDTH,22));
		ch.slider.setMinimumSize(new Dimension(SLIDER_MIN_WIDTH,22));
		c.gridy = 1;
		c.fill = GridBagConstraints.HORIZONTAL;
		row.add(ch.slider,c);
		// presets + spinner
		c.gridy = 2;
		c.gridwidth = 1;
		c.fill = GridBagConstraints.NONE;
		row.add(presets,c);
		c.gridx = 2;
		c.anchor = GridBagConstraints.EAST;
		row.add(ch.spinner,c);
		// colonne vide qui absorbe la largeur restante : la ligne reste compacte, calée à gauche
		c.gridx = 3;
		c.gridy = 0;
		c.weightx = 1;
		row.add(Box.createHorizontalGlue(),c);

		setUI(ch,safe(ch.get.getAsDouble()));
		return row;
	}

	/** Crée le slider et le spinner du canal*/
	private JPanel createControls(Channel ch) {
		ch.slider = new JSlider(JSlider.HORIZONTAL,(int)Math.round(MIN*100),(int)Math.round(MAX*100),100);
		ch.spinner = spinner(1.00);

		// presets
		JPanel presets = new JPanel(new FlowLayout(FlowLayout.LEFT,3,0));
		for(double v:new double[]{MIN,1.0,MAX}){
			JButton b = new JButton(df.format(v)+"×");
			b.setMargin(new Insets(1,4,1,4));
			b.setFont(b.getFont().deriveFont(10f));
			b.addActionListener(e->{
				setUI(ch,v);
				if(live) debounce.restart();
			});
			presets.add(b);
		}

		// slider -> spinner (+ apply à fin de drag si pas Live)
		ch.slider.addChangeListener(e->{
			if(syncing) return;
			syncing = true;
			ch.spinner.setValue(ch.slider.getValue()/100.0);
			if(live) debounce.restart();
			else if(!ch.slider.getValueIsAdjusting()) applyToParametersAndSave();
			syncing = false;
		});

		// spinner -> slider (+ apply si Live)
		ch.spinner.addChangeListener(e->{
			if(syncing) return;
			syncing = true;
			ch.slider.setValue((int)Math.round(((Number)ch.spinner.getValue()).doubleValue()*100));
			if(live) debounce.restart();
			syncing = false;
		});
		return presets;
	}

	private static JSpinner spinner(double init) {
		JSpinner sp = new JSpinner(new SpinnerNumberModel(init,MIN,MAX,0.01));
		sp.setEditor(new JSpinner.NumberEditor(sp,"0.00")); // affiche toujours 2 décimales (1,00 et non 1)
		sp.setPreferredSize(new Dimension(64,22));
		return sp;
	}

	private static ImageIcon loadIconFromFile(String imageName, int size) {
		try{
			String basePath = System.getProperty("user.dir")+File.separator+"icons"+File.separator+"sliders"
			        +File.separator;
			File file = new File(basePath+imageName+".png");
			if(!file.exists()){
				System.err.println("Icône non trouvée : "+file.getAbsolutePath());
				return null;
			}
			Image img = javax.imageio.ImageIO.read(file);
			if(img!=null&&size>0) img = img.getScaledInstance(size,size,Image.SCALE_SMOOTH);
			return new ImageIcon(img);
		}catch(Exception e){
			e.printStackTrace();
			return null;
		}
	}

	// ---------- Helpers de synchro UI ----------
	private void setUI(Channel ch, double v) {
		v = safe(v);
		syncing = true;
		ch.spinner.setValue(v);
		ch.slider.setValue((int)Math.round(v*100));
		syncing = false;
	}

	private void setAllTo(double v) { for(Channel ch:channels) setUI(ch,v); }

	private static double safe(double v) {
		if(Double.isNaN(v)||Double.isInfinite(v)||v<MIN||v>MAX) return 1.0;
		return v;
	}

	// ---------- Application & CSV ----------
	/** Applique à C_Parameters les seules valeurs qui ont changé, et les journalise */
	private void applyToParameters() {
		for(Channel ch:channels){
			double v = ((Number)ch.spinner.getValue()).doubleValue();
			Double prev = lastApplied.get(ch.id);
			if(prev==null||Math.abs(prev-v)>EPS){
				ch.set.accept(v);
				A_Protocol.event("C_UserPanelEnergyLinearGridV2","!!!!!! PATRIMONIAL WEIGHT CHANGED: "+ch.label+"("
				        +ch.id+") "+v,false);
				lastApplied.put(ch.id,v);
			}
		}
	}

	private void applyToParametersAndSave() {
		applyToParameters();
		saveCSV();
	}

	private boolean loadCSV() {
		if(!CSV_FILE.exists()) return false;
		Map<String,Double> map = new LinkedHashMap<>();
		try(BufferedReader r = Files.newBufferedReader(CSV_FILE.toPath(),StandardCharsets.UTF_8)){
			String line = r.readLine(); // en-tête
			while((line = r.readLine())!=null){
				String[] parts = line.split(",");
				if(parts.length>=2) map.put(parts[0].trim(),parseSafe(parts[1].trim(),1.0));
			}
		}catch(IOException ioe){
			ioe.printStackTrace();
			return false;
		}
		// applique aux canaux connus (ignore les clés inconnues)
		for(Channel ch:channels) setUI(ch,map.getOrDefault(ch.id,safe(ch.get.getAsDouble())));
		return true;
	}

	private void saveCSV() {
		try(BufferedWriter w = Files.newBufferedWriter(CSV_FILE.toPath(),StandardCharsets.UTF_8)){
			w.write("name,value\n");
			for(Channel ch:channels){
				double v = ((Number)ch.spinner.getValue()).doubleValue();
				w.write(String.format(Locale.ROOT,"%s,%.6f%n",ch.id,v));
			}
		}catch(IOException ioe){
			ioe.printStackTrace();
			JOptionPane.showMessageDialog(this,"Erreur de sauvegarde CSV: "+ioe.getMessage(),"Erreur",
			        JOptionPane.ERROR_MESSAGE);
		}
	}

	private static double parseSafe(String s, double def) {
		try{
			return Double.parseDouble(s);
		}catch(Exception e){
			return def;
		}
	}

	/** Hauteur bloquée à la hauteur préférée : dans le BoxLayout vertical du tableau de bord, le panneau ne s'étire
	 * qu'en largeur */
	@Override
	public Dimension getMaximumSize() { return new Dimension(Integer.MAX_VALUE,getPreferredSize().height); }

	@Override
	public float getAlignmentX() { return Component.LEFT_ALIGNMENT; }
}

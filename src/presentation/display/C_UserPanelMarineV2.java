package presentation.display;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

import data.C_Parameters;
import data.constants.I_ConstantPNMC;
import presentation.epiphyte.C_InspectorPopulationMarine;

/** Version 2 du tableau de bord marin (maquette 20261019-MIAGE2_UserPanel, phase 2) : panneau unique qui regroupe le
 * tableau de bord (titre, date, compteurs), une console à onglets Output / Error réduite à quelques lignes (l'onglet
 * Error passe en rouge avec un compteur quand une erreur arrive) et le contrôle des poids énergétiques
 * (C_UserPanelEnergyLinearGridV2). Copie de C_UserPanelMarine, conservée telle quelle.
 * @author JLF 2024, rev. Dan Moulinie & Quoc-Kim Bui, MIAGE 12.2026 */
public class C_UserPanelMarineV2 extends C_UserPanel implements I_ConstantPNMC {
	//
	// FIELDS
	//
	protected static final long serialVersionUID = 1L;
	/** Hauteur (px) de la console : environ 6 lignes */
	private static final int CONSOLE_HEIGHT = 80;
	private static final String TAB_OUT = "Console Output", TAB_ERR = "Console Error";
	private static final int ERR_TAB = 1;
	private C_Meter meterPlankton, meterEnergy;
	private JTabbedPane consoleTabs;
	/** Lignes d'erreur arrivées depuis la dernière ouverture de l'onglet Error (modifié sur l'EDT uniquement) */
	private int unreadErrors = 0;
	//
	// CONSTRUCTOR
	//
	public C_UserPanelMarineV2() {
		super();
		// La hauteur du titre (image réduite) et des compteurs (retour à la ligne) dépend de la largeur du panneau
		this.addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				SwingUtilities.invokeLater(C_UserPanelMarineV2.this::fitBlockHeights);
			}
		});
	}
	//
	// OVERRIDEN METHODS
	//
	@Override
	/** Initialise les composants du tableau de bord */
	protected void initTop() {
		super.initTop();
		// Titre : l'image prend toute la largeur disponible (réduite si le panneau est étroit)
		Component[] title = this.titleBox.getComponents();
		this.titleBox.removeAll();
		this.titleBox.setLayout(new BorderLayout());
		for (Component c : title)
			this.titleBox.add(c, BorderLayout.CENTER);
		// C. BOXES METERS - 1.BOX POPULATION
		this.meterPlankton = new C_Meter("Plancton (X1E3)", true, 1000);
		this.metersPopulation.add(this.meterPlankton.getPan());
		this.meterEnergy = new C_Meter("max energy (X1E3)", true, 1000);
		this.metersPopulation.add(this.meterEnergy.getPan());
		// Compteurs : passent à la ligne quand le panneau est trop étroit au lieu d'être coupés
		this.metersPopulation.setLayout(new WrapLayout(FlowLayout.LEFT, 4, 0));
	}
	@Override
	/** Consoles réduites à quelques lignes, puis contrôle des poids énergétiques */
	protected void initBottom() {
		// D. BOX CONSOLE OUT //
		C_UserPanel.consoleOut = createConsole();
		consoleOut.setPreferredSize(new Dimension(10, CONSOLE_HEIGHT));
		System.setOut(consoleOut.getOut());
		// E. BOX CONSOLE ERR //
		C_UserPanel.consoleErr = createConsole();
		consoleErr.setPreferredSize(new Dimension(10, CONSOLE_HEIGHT));
		// Une seule console à onglets (Output / Error) : la console d'erreur ne prend plus de place
		this.consoleTabs = new JTabbedPane(JTabbedPane.TOP);
		this.consoleTabs.addTab(TAB_OUT, consoleOut);
		this.consoleTabs.addTab(TAB_ERR, consoleErr);
		this.consoleTabs.addChangeListener(e -> {
			if (this.consoleTabs.getSelectedIndex() == ERR_TAB) clearErrorSignal();
		});
		System.setErr(new PrintStream(new ErrorSignalStream(consoleErr.getErr()), true));

		JPanel consoles = new JPanel(new BorderLayout());
		consoles.add(this.consoleTabs, BorderLayout.CENTER);
		consoles.setAlignmentX(Component.LEFT_ALIGNMENT);
		consoles.setMaximumSize(new Dimension(Integer.MAX_VALUE, consoles.getPreferredSize().height));
		this.consoleOutBox = consoles; // largeur ajustée au redimensionnement par C_UserPanel
		this.add(consoles);

		// F. BOX ENERGY CONTROL //
		this.add(new C_UserPanelEnergyLinearGridV2());

		fitBlockHeights();
		// l'espace en trop va au bas du panneau
		this.add(Box.createVerticalGlue());
	}
	@Override
	/** Met à jour les données des compteurs */
	protected void update_Meters() {
		super.update_Meters();
		this.meterPlankton.setData(C_InspectorPopulationMarine.planktonList.size());
		this.meterEnergy.setData(C_InspectorPopulationMarine.maxEnergy_Ukcal);
		C_InspectorPopulationMarine.planktonExport = 0;
	}
	@Override
	/** Gestion de l'image centrale (JLF - 2011, 2018, 2025) */
	protected JLabel createTitleBlock(String FileName) {
		String fileName = "";
		switch (C_Parameters.PROTOCOL) {
			case PNMC_DRIFTERS :
				fileName = "icons/titleDrifters.1.gif";
				break;
			case PNMC_PLANKTON :
				fileName = "icons/titlePlancton.1.gif";
				break;
			case PNMC_NEKTON :
				fileName = "icons/titleNecton.gif";
				break;
			case PNMC_SHIPS :
				fileName = "icons/titleShips.gif";
				break;
			case PNMC_TEMPERATURE :
				fileName = "icons/titleTemperature.gif";
				break;
			case PNMC_SHIPS_ASTAR :
				fileName = "icons/titleShips.gif";
				break;
		}
		super.createTitleBlock(fileName); // charge this.img
		return new ScaledImageLabel(this.img);
	}
	//
	// METHODS
	//
	/** Bloque chaque bloc à sa hauteur préférée (aucun n'est écrasé ni étiré) ; à refaire quand la largeur change,
	 * puisque la hauteur du titre et des compteurs en dépend */
	private void fitBlockHeights() {
		boolean changed = false;
		for (Component c : this.getComponents()) {
			if (!(c instanceof JPanel) || c instanceof C_UserPanelEnergyLinearGridV2) continue;
			Dimension max = new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height);
			if (!max.equals(c.getMaximumSize())) {
				((JComponent) c).setMaximumSize(max);
				changed = true;
			}
		}
		if (changed) this.revalidate();
	}
	/** Image du titre réduite à la largeur disponible (jamais agrandie), proportions conservées */
	private static class ScaledImageLabel extends JLabel {
		private static final long serialVersionUID = 1L;
		private final Image image;
		ScaledImageLabel(Image image) {
			this.image = image;
		}
		private double scale() {
			int w = this.image == null ? 0 : this.image.getWidth(null);
			return (w <= 0 || getWidth() <= 0) ? 1. : Math.min(1., getWidth() / (double) w);
		}
		@Override
		public Dimension getPreferredSize() {
			if (this.image == null) return super.getPreferredSize();
			return new Dimension(this.image.getWidth(null), (int) Math.ceil(this.image.getHeight(null) * scale()));
		}
		@Override
		public Dimension getMinimumSize() {
			return new Dimension(0, getPreferredSize().height);
		}
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			if (this.image == null) return;
			double s = scale();
			Graphics2D g2 = (Graphics2D) g.create();
			g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2.drawImage(this.image, 0, 0, (int) (this.image.getWidth(null) * s), (int) (this.image.getHeight(null)
					* s), null);
			g2.dispose();
		}
	}
	/** FlowLayout qui passe à la ligne et donne la hauteur correspondante (d'après WrapLayout, R. Camick) */
	private static class WrapLayout extends FlowLayout {
		private static final long serialVersionUID = 1L;
		WrapLayout(int align, int hgap, int vgap) {
			super(align, hgap, vgap);
		}
		@Override
		public Dimension preferredLayoutSize(Container target) {
			return layoutSize(target, true);
		}
		@Override
		public Dimension minimumLayoutSize(Container target) {
			Dimension d = layoutSize(target, false);
			d.width -= getHgap() + 1;
			return d;
		}
		private Dimension layoutSize(Container target, boolean preferred) {
			synchronized (target.getTreeLock()) {
				// largeur disponible : celle du conteneur, ou à défaut celle d'un parent déjà dimensionné
				Container c = target;
				while (c.getSize().width == 0 && c.getParent() != null)
					c = c.getParent();
				int targetWidth = c.getSize().width == 0 ? Integer.MAX_VALUE : c.getSize().width;
				Insets insets = target.getInsets();
				int maxWidth = targetWidth - (insets.left + insets.right + getHgap() * 2);
				Dimension dim = new Dimension(0, 0);
				int rowWidth = 0, rowHeight = 0;
				for (Component m : target.getComponents()) {
					if (!m.isVisible()) continue;
					Dimension d = preferred ? m.getPreferredSize() : m.getMinimumSize();
					if (rowWidth + d.width > maxWidth && rowWidth > 0) {
						dim.width = Math.max(dim.width, rowWidth);
						dim.height += rowHeight + getVgap();
						rowWidth = 0;
						rowHeight = 0;
					}
					if (rowWidth > 0) rowWidth += getHgap();
					rowWidth += d.width;
					rowHeight = Math.max(rowHeight, d.height);
				}
				dim.width = Math.max(dim.width, rowWidth);
				dim.height += rowHeight;
				dim.width += insets.left + insets.right + getHgap() * 2;
				dim.height += insets.top + insets.bottom + getVgap() * 2;
				return dim;
			}
		}
	}
	/** Signale sur l'onglet Error (titre en rouge + nombre de lignes) qu'une erreur est arrivée, si on ne le regarde pas */
	private void signalError(int newLines) {
		SwingUtilities.invokeLater(() -> {
			if (this.consoleTabs.getSelectedIndex() == ERR_TAB) return;
			this.unreadErrors += newLines;
			this.consoleTabs.setTitleAt(ERR_TAB, TAB_ERR + " (" + this.unreadErrors + ")");
			this.consoleTabs.setForegroundAt(ERR_TAB, Color.RED);
		});
	}
	/** Remet l'onglet Error dans son état normal (appelé quand on l'ouvre) */
	private void clearErrorSignal() {
		this.unreadErrors = 0;
		this.consoleTabs.setTitleAt(ERR_TAB, TAB_ERR);
		this.consoleTabs.setForegroundAt(ERR_TAB, null);
	}
	/** Flux d'erreur : écrit dans la console Error et compte les lignes pour signalError() */
	private class ErrorSignalStream extends FilterOutputStream {
		ErrorSignalStream(OutputStream target) {
			super(target);
		}
		@Override
		public void write(int b) throws IOException {
			this.out.write(b);
			if (b == '\n') signalError(1);
		}
		@Override
		public void write(byte[] b, int off, int len) throws IOException {
			this.out.write(b, off, len);
			int lines = 0;
			for (int i = off; i < off + len; i++)
				if (b[i] == '\n') lines++;
			if (lines > 0) signalError(lines);
		}
	}
	@Override
	public String toString() {
		return "MelaneSim user panel V2";
	}
}

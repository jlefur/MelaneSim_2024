package presentation.display;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Rectangle;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/** Version 2 du User Panel (maquette 20261019-MIAGE2_UserPanel, phase 2) : plus de boutons ni de cartes, un panneau
 * unique (C_UserPanelMarineV2) avec barre de défilement verticale. Copie de C_UserPanelMasterButtons, conservée telle
 * quelle ; on choisit la version dans MelaneSim.rs/repast.simphony.userpanel.ui.DefaultUserPanelDescriptorAction_marine.xml
 * (C_UserPanelMasterButtonsCreator ou C_UserPanelMasterButtonsV2Creator).
 * @author Dan Moulinie & Quoc-Kim Bui, MIAGE 12.2026 */
public class C_UserPanelMasterButtonsV2 extends JPanel {

	private static final long serialVersionUID = 1L;

	/** Repast place le User Panel dans son propre JScrollPane (RSGui.addPlaceHolderUserPanel). On prend exactement la
	 * taille visible de ce JScrollPane : c'est notre barre de défilement verticale qui sert, et rien ne déborde à droite
	 * (titre réduit, compteurs à la ligne) */
	@Override
	public Dimension getPreferredSize() {
		JViewport repastViewport = (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
		if (repastViewport != null && repastViewport.getWidth() > 0) return repastViewport.getExtentSize();
		return super.getPreferredSize();
	}

	@Override
	public Dimension getMinimumSize() { return new Dimension(0, 0); }

	public C_UserPanelMasterButtonsV2() {
		super(new BorderLayout());
		JPanel content = new WidthTrackingPanel();
		content.add(new C_UserPanelMarineV2(), BorderLayout.CENTER);
		JScrollPane scroll = new JScrollPane(content, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
				ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
		scroll.getVerticalScrollBar().setUnitIncrement(16);
		scroll.setBorder(null);
		scroll.setMinimumSize(new Dimension(0, 0));
		add(scroll, BorderLayout.CENTER);
	}

	/** Panneau qui prend la largeur du JScrollPane (rien n'est coupé à droite) et au moins sa hauteur */
	private static class WidthTrackingPanel extends JPanel implements Scrollable {
		private static final long serialVersionUID = 1L;

		WidthTrackingPanel() { super(new BorderLayout()); }

		@Override
		public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

		@Override
		public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) { return 16; }

		@Override
		public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
			return orientation == SwingConstants.VERTICAL ? r.height : r.width;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() { return true; }

		@Override
		public boolean getScrollableTracksViewportHeight() {
			// remplit la fenêtre si elle est plus haute que le contenu, sinon défilement
			return getParent() != null && getParent().getHeight() > getPreferredSize().height;
		}
	}
}

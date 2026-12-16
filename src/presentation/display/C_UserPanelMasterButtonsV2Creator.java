package presentation.display;

import javax.swing.JPanel;
import repast.simphony.userpanel.ui.UserPanelCreator;

/** Crée le User Panel version 2 (panneau unique). Voir C_UserPanelMasterButtonsV2. */
public class C_UserPanelMasterButtonsV2Creator implements UserPanelCreator {
  @Override
  public JPanel createPanel() {
    return new C_UserPanelMasterButtonsV2();
  }
}

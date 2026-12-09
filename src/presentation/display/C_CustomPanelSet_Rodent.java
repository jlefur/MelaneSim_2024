package presentation.display;

import java.awt.BasicStroke;
import java.awt.Color;

import org.jfree.chart.plot.XYPlot;

import presentation.epiphyte.C_InspectorBorreliaCrocidurae;
import presentation.epiphyte.C_InspectorCMR;
import presentation.epiphyte.C_InspectorFossorialRodents;
import presentation.epiphyte.C_InspectorGenetic;
import presentation.epiphyte.C_InspectorHybrid;
import presentation.epiphyte.C_InspectorOrnithodorosSonrai;
import presentation.epiphyte.C_InspectorPopulationRodent;
import presentation.epiphyte.C_InspectorTransportation;
import presentation.epiphyte.C_InspectorVegetation;
import repast.simphony.engine.environment.GUIRegistryType;
import repast.simphony.engine.environment.RunState;
import repast.simphony.essentials.RepastEssentials;

/** Initialise la simulation avec des onglets "programmables"
 * @author A. Realini, rev. J. Le Fur 02.2013, O2.2017, 02.2021 */
public class C_CustomPanelSet_Rodent extends C_CustomPanelSet {
	// the following are meant to avoid multiple calls to ContextCreator (see execute()) // JLF 02.2013
	// protected C_InspectorPopulationRodent inspector;
	private C_CustomPanelFactory curveFIS, curveRates, curveVegetation, curveOrnithodoros, curvedesease;
	// the following are meant to avoid multiple calls to ContextCreator (see execute()) // JLF 02.2013
	private static C_InspectorHybrid hybridInspector = null;
	private static C_InspectorTransportation transportationInspector = null;
	private static C_InspectorGenetic geneticInspector = null;
	private static C_InspectorCMR C_InspectorCMR = null;// Ajout Malick
	private static C_InspectorVegetation vegetationInspector = null;
	private static C_InspectorOrnithodorosSonrai ornithodorosInspector = null;

	protected void initWorldSpecificPlots(RunState runState) {
		XYPlot plot;
		// POPULATIONS SIZES
		curvePopSize.getChart().addXYSerie("PopMales");
		curvePopSize.getChart().addXYSerie("PopFemales");
		curvePopSize.getChart().addXYSerie("WanderingRodents");
		curvePopSize.getChart().addXYSerie("LoadedRodents(x10)");
		plot = curvePopSize.getChart().getChartPanel().getChart().getXYPlot();
		plot.getRenderer().setSeriesPaint(0, Color.BLUE);
		plot.getRenderer().setSeriesPaint(1, Color.RED);
		plot.getRenderer().setSeriesPaint(2, Color.GREEN);
		plot.getRenderer().setSeriesPaint(3, Color.BLACK);
		plot.getRenderer().setSeriesPaint(4, Color.MAGENTA);
		plot.getRenderer().setSeriesPaint(5, Color.CYAN);
		plot.getRenderer().setSeriesPaint(6, Color.ORANGE);
		plot.getRenderer().setSeriesPaint(7, Color.GREEN);
		plot.getRenderer().setSeriesPaint(8, Color.darkGray);
		plot.getRenderer().setSeriesPaint(9, Color.LIGHT_GRAY);

		// DISPERSAL
		curveDispersal.getChart().addXYSerie("MaxFemaleDispersal");
		curveDispersal.getChart().addXYSerie("MaxMaleDispersal");
		curveDispersal.getChart().addXYSerie("MeanFemaleDispersal");
		curveDispersal.getChart().addXYSerie("MeanMaleDispersal");
		plot = curveDispersal.getChart().getChartPanel().getChart().getXYPlot();
		plot.getRenderer().setSeriesPaint(0, Color.PINK);
		plot.getRenderer().setSeriesPaint(1, Color.CYAN);
		plot.getRenderer().setSeriesPaint(2, Color.MAGENTA);
		plot.getRenderer().setSeriesPaint(3, Color.BLUE);
		plot.getRenderer().setSeriesPaint(4, Color.DARK_GRAY);
		plot.getRenderer().setSeriesPaint(5, Color.GREEN);
		if (C_InspectorCMR != null) {
			curvePopSize.getChart().addXYSerie("MNA");
			curvePopSize.getChart().addXYSerie("TrapSystem");
			curveDispersal.getChart().addXYSerie("DRS");
			curveDispersal.getChart().addXYSerie("DMR");
		}
		if (hybridInspector != null) {
			curvePopSize.getChart().addXYSerie("M.ery");
			curvePopSize.getChart().addXYSerie("M.nat");
			curvePopSize.getChart().addXYSerie("M.laz");
			curvePopSize.getChart().addXYSerie("Hybrids");
		}
		// RATES
		curveRates = new C_CustomPanelFactory("Rates", C_Chart.LINE, "Ticks", "rate (%)");
		runState.getGUIRegistry().addDisplay("Rates", GUIRegistryType.OTHER, curveRates);
		curveRates.getChart().addXYSerie("Death");
		curveRates.getChart().addXYSerie("Birth");
		curveRates.getChart().addXYSerie("WanderingRodents");

		// FIS
		if (geneticInspector != null) {
			curveFIS = new C_CustomPanelFactory("Fixation index (FIS)", C_Chart.LINE, "Ticks", "Fixation Index (FIS)");
			runState.getGUIRegistry().addDisplay("FIS", GUIRegistryType.OTHER, curveFIS);
			curveFIS.getChart().addXYSerie("Fixation Index");
		}

		// TRANSPORTATION
		if (transportationInspector != null) {
			// citiesBars = new C_CustomPanelFactory("Carriers & rodents in cities", C_Chart.BAR, "city", "N
			// carriers/rodents AGENTS");
			// runState.getGUIRegistry().addDisplay("Transportation", GUIRegistryType.OTHER, citiesBars);
		}

		// VEGETATION
		if (vegetationInspector != null) {
			curveVegetation = new C_CustomPanelFactory("Total energy (Vegetation)", C_Chart.LINE, "Tick",
					"mean energy (pseudo-kcal)");
			runState.getGUIRegistry().addDisplay("Vegetation and rain", GUIRegistryType.OTHER, curveVegetation);
			curveVegetation.getChart().addXYSerie("ShrubEnergy");
			curveVegetation.getChart().addXYSerie("CropEnergy");
			curveVegetation.getChart().addXYSerie("GrassEnergy");
			curveVegetation.getChart().addXYSerie("TotalRainFall");
			plot = curveVegetation.getChart().getChartPanel().getChart().getXYPlot();
			plot.getRenderer().setSeriesPaint(0, Color.PINK);
			plot.getRenderer().setSeriesPaint(1, Color.GREEN);
			plot.getRenderer().setSeriesPaint(2, Color.BLUE);
			plot.getRenderer().setSeriesPaint(3, Color.BLACK);
			plot.getRenderer().setSeriesStroke(3, new BasicStroke(.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
					1.0f, new float[]{10.0f, 6.0f}, 0.0f));
		}

		// ORNITHODOROS
		if (ornithodorosInspector != null) {
			curveOrnithodoros = new C_CustomPanelFactory("Tick action curve", C_Chart.LINE, "Tick", "Actions");
			runState.getGUIRegistry().addDisplay("Ticks", GUIRegistryType.OTHER, curveOrnithodoros);
			curveOrnithodoros.getChart().addXYSerie("Births");
			// curveOrnithodoros.getChart().addXYSerie("Hibernation Average");
			curveOrnithodoros.getChart().addXYSerie("Bites");
			curveOrnithodoros.getChart().addXYSerie("Infected");
			// curveOrnithodoros.getChart().addXYSerie("Population");
			// curveOrnithodoros.getChart().addXYSerie("Male");
			// curveOrnithodoros.getChart().addXYSerie("Female");
			plot = curveOrnithodoros.getChart().getChartPanel().getChart().getXYPlot();
			plot.getRenderer().setSeriesPaint(0, Color.BLUE);
			plot.getRenderer().setSeriesPaint(1, Color.DARK_GRAY);
			plot.getRenderer().setSeriesPaint(2, Color.PINK);
			plot.getRenderer().setSeriesPaint(3, Color.GREEN);
			plot.getRenderer().setSeriesPaint(4, Color.YELLOW);
			plot.getRenderer().setSeriesPaint(5, Color.ORANGE);

			// DESEASE CURVE
			curvedesease = new C_CustomPanelFactory("Desease curve", C_Chart.LINE, "Tick", "Infected size");
			runState.getGUIRegistry().addDisplay("Infected size", GUIRegistryType.OTHER, curvedesease);
			curvedesease.getChart().addXYSerie("Infected Ticks");
			curvedesease.getChart().addXYSerie("Healthy Ticks");
			curvedesease.getChart().addXYSerie("Infected Rodent");
			curvedesease.getChart().addXYSerie("Healthy Rodent");
			plot = curvedesease.getChart().getChartPanel().getChart().getXYPlot();
			plot.getRenderer().setSeriesPaint(0, Color.PINK);
			plot.getRenderer().setSeriesPaint(1, Color.GREEN);
			plot.getRenderer().setSeriesPaint(2, Color.red);
			plot.getRenderer().setSeriesPaint(3, Color.BLUE);
		}
	}

	@Override
	public String toString() {
		return "SimMastoInitializer";
	}

	@Override
	/** Use it for no graphs in the GUI */
	public void execute0() {}

	@Override
	/** Update each series with the corresponding data */
	public void execute() {
		super.execute();

		// BURROWS
		/*
		 * if (burrowInspector != null) curvePopSize.getChart().setData("WanderingRodents", this.date_Ums,
		 * burrowInspector .getWanderingRodents_Upercent() * C_InspectorPopulation.rodentList.size());
		 */
		// POPULATION DISPLAY
		curvePopSize.getChart().setData("PopMales", this.date_Ums, C_InspectorPopulationRodent
				.getNbMales());
		curvePopSize.getChart().setData("PopFemales", this.date_Ums, C_InspectorPopulationRodent
				.getNbFemales());

		// DISPERSAL DISPLAY
		curveDispersal.getChart().setData("MaxFemaleDispersal", this.date_Ums, ((C_InspectorPopulationRodent) populationInspector)
				.getMaxFemaleDispersal());
		curveDispersal.getChart().setData("MaxMaleDispersal", this.date_Ums, ((C_InspectorPopulationRodent) populationInspector)
				.getMaxMaleDispersal());
		curveDispersal.getChart().setData("MeanMaleDispersal", this.date_Ums, ((C_InspectorPopulationRodent) populationInspector)
				.getMeanMaleDispersal());
		curveDispersal.getChart().setData("MeanFemaleDispersal", this.date_Ums, ((C_InspectorPopulationRodent) populationInspector)
				.getMeanFemaleDispersal());

		// TRANSPORTATION
		if (transportationInspector != null)
			curvePopSize.getChart().setData("LoadedRodents(x10)", this.date_Ums,
					transportationInspector.getCarriersLoad_Urodent() * 10);
		// HYBRIDIZATION IN POPULATION DISPLAY
		if (hybridInspector != null) {
			curvePopSize.getChart().setData("Hybrids", this.date_Ums, hybridInspector.getNbHybrids());
			curvePopSize.getChart().setData("M.ery", this.date_Ums, hybridInspector.getNbEry());
			curvePopSize.getChart().setData("M.laz", this.date_Ums, hybridInspector.getNbLazarus());
			curvePopSize.getChart().setData("M.nat", this.date_Ums, hybridInspector.getNbNat());
		}
		// CMR DISPLAY
		if (C_InspectorCMR != null) {
			curvePopSize.getChart().setData("MNA", this.date_Ums, C_InspectorCMR.getCurrentMNA());
			curvePopSize.getChart().setData("TrapSystem", this.date_Ums, C_InspectorCMR
					.getTrapAreaPopulation_Urodent());
			curveDispersal.getChart().setData("DRS", this.date_Ums, C_InspectorCMR.getCurrentDRS());
			curveDispersal.getChart().setData("DMR", this.date_Ums, C_InspectorCMR.getCurrentDMR());
		}
		// FIS DISPLAY
		if (geneticInspector != null)
			curveFIS.getChart().setData("Fixation Index", this.date_Ums, geneticInspector
					.getFixationIndex());
		// RATES DISPLAY
		curveRates.getChart().setData("Birth", this.date_Ums, ((double) ((C_InspectorPopulationRodent) populationInspector).getBirthRatio()
				* 100));
		curveRates.getChart().setData("Death", this.date_Ums, ((double) ((C_InspectorPopulationRodent) populationInspector).getDeathRatio()
				* 100));
		// if (burrowInspector != null)
		// curveRates.getChart().setData("WanderingRodents", this.date_Ums, burrowInspector
		// .getWanderingRodents_Upercent() * 100);
		// CITIES BARS DISPLAY (RODENTS & CARRIERS BY CITY)
		if (transportationInspector != null) {/*
												 * for (C_City oneCity : transportationInspector.getCityList()) {
												 * citiesBars.getChart().setBarData(oneCity.getFullRodentList().size(),
												 * "rodent pop.", oneCity.toString()); // TODO number in source 2015.10 JLF HC
												 * graph multiplier
												 * citiesBars.getChart().setBarData(oneCity.getFullLoad_Ucarrier() * 10,
												 * "carrier pop.", oneCity.toString()); } citiesBars.getChart().setTitle(
												 * transportationInspector.getCarrierList().size() *
												 * C_Parameters.HUMAN_SUPER_AGENT_SIZE + " carriers total; " +
												 * C_InspectorPopulation.getNbRodents() * C_Parameters.RODENT_SUPER_AGENT_SIZE +
												 * "000 rodents total");
												 */}
		// VEGETATION DISPLAY
		if (vegetationInspector != null) {
			int nbVegetationAgents = vegetationInspector.getVegetationList().size();
			nbVegetationAgents = 1;// to compute sum instead of mean, may be commented if needed
			curveVegetation.getChart().setData("ShrubEnergy", this.date_Ums, vegetationInspector
					.getShrubEnergy() / nbVegetationAgents);
			curveVegetation.getChart().setData("CropEnergy", this.date_Ums, vegetationInspector
					.getCropEnergy() / nbVegetationAgents);
			curveVegetation.getChart().setData("GrassEnergy", this.date_Ums, vegetationInspector
					.getGrassEnergy() / nbVegetationAgents);
			// TODO number in source 2016.07 JLF rainFall multiplier (arbitrary)
			curveVegetation.getChart().setData("TotalRainFall", this.date_Ums, vegetationInspector
					.getTotalPrecipitation_Umm());
		}
		// ORNITHODOROS DISPLAY
		if (ornithodorosInspector != null) {
			curveOrnithodoros.getChart().setData("Births", this.date_Ums, ornithodorosInspector
					.getBirthNumber());
			curveOrnithodoros.getChart().setData("Bites", this.date_Ums, ornithodorosInspector
					.getBiteNumber());
			curvedesease.getChart().setData("Infected Ticks", this.date_Ums, ornithodorosInspector
					.getInfectedNumber());
			curvedesease.getChart().setData("Healthy Ticks", this.date_Ums, ornithodorosInspector
					.getHealthyNumber());
			// curveOrnithodoros.getChart().setData("Hibernation Average", this.date_Ums,
			// ornithodorosInspector.getHibernationAverage());
			// curveOrnithodoros.getChart().setData("Population", this.date_Ums,
			// ornithodorosInspector.getTicksNumber());
			// curveOrnithodoros.getChart().setData("Male", this.date_Ums, ornithodorosInspector.getTickMale());
			// curveOrnithodoros.getChart().setData("Female", this.date_Ums,
			// ornithodorosInspector.getTickFemale());
			// INFECTED RODENT DISPLAY
			curvedesease.getChart().setData("Infected Rodent", this.date_Ums, ((C_InspectorPopulationRodent) populationInspector)
					.getInfectedRodents());
			curvedesease.getChart().setData("Healthy Rodent", this.date_Ums, ((C_InspectorPopulationRodent) populationInspector)
					.getHealthyRodent());
		}
	}
	public static void addHybridInspector(C_InspectorHybrid inspector) {
		hybridInspector = inspector;
	}
	public static void addGeneticInspector(C_InspectorGenetic inspector) {
		geneticInspector = inspector;
	}
	public static void addTransportationInspector(C_InspectorTransportation inspector) {
		transportationInspector = inspector;
	}
	public static void addBurrowInspector(C_InspectorFossorialRodents inspector) {}
	public static void addCMRInspector(C_InspectorCMR inspector) {
		C_InspectorCMR = inspector;
	}
	public static void addVegetationInspector(C_InspectorVegetation inspector) {
		vegetationInspector = inspector;
	}
	public static void addOrnithodorosInspector(C_InspectorOrnithodorosSonrai inspector) {
		ornithodorosInspector = inspector;
	}
	public static void addBorreliaInspector(C_InspectorBorreliaCrocidurae inspector) {}
}

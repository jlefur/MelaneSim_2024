package presentation.display;

import java.awt.Color;
import java.awt.BasicStroke;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.plot.XYPlot;

import presentation.epiphyte.C_InspectorPopulationMarine;
import repast.simphony.engine.environment.RunState;
import repast.simphony.essentials.RepastEssentials;

/** Initialise la simulation avec des onglets "programmables"
 * @author JLF 2024 */
public class C_CustomPanelSetMarine extends C_CustomPanelSet {
	//
	// OVERRIDEN METHODS
	//
	@Override
	protected void initWorldSpecificPlots(RunState runState) {
		XYPlot plot;
		// POPULATIONS SIZES
		plot = curvePopSize.getChart().getChartPanel().getChart().getXYPlot();
		plot.getRenderer().setSeriesPaint(0,Color.BLUE);
		plot.getRenderer().setSeriesPaint(1,Color.RED);
		plot.getRenderer().setSeriesPaint(2,Color.GREEN);
		plot.getRenderer().setSeriesPaint(3,Color.BLACK);
		plot.getRenderer().setSeriesPaint(4,Color.MAGENTA);
		plot.getRenderer().setSeriesPaint(5,Color.CYAN);
		plot.getRenderer().setSeriesPaint(6,Color.ORANGE);
		plot.getRenderer().setSeriesPaint(7,Color.GREEN);
		plot.getRenderer().setSeriesPaint(8,Color.darkGray);
		plot.getRenderer().setSeriesPaint(9,Color.LIGHT_GRAY);
		// curvePopSize.getChart().addXYSerie("Plankton ExportImport");

		plot = curveEnergy.getChart().getChartPanel().getChart().getXYPlot();
		plot.getRenderer().setSeriesPaint(0,Color.BLUE);
		plot.getRenderer().setSeriesPaint(1,Color.RED);
		plot.getRenderer().setSeriesPaint(2,Color.GREEN);
		plot.getRenderer().setSeriesPaint(3,Color.BLACK);
		plot.getRenderer().setSeriesPaint(4,Color.MAGENTA);
		plot.getRenderer().setSeriesPaint(5,Color.CYAN);
		plot.getRenderer().setSeriesPaint(6,Color.ORANGE);
		plot.getRenderer().setSeriesPaint(7,Color.GREEN);
		plot.getRenderer().setSeriesPaint(8,Color.darkGray);
		plot.getRenderer().setSeriesPaint(9,Color.LIGHT_GRAY);

		curveDispersal.getChart().addXYSerie("Plankton Mean Dispersal");
		curveDispersal.getChart().addXYSerie("Plankton Max Dispersal");
		curveDispersal.getChart().addXYSerie("Nekton Mean Dispersal");
		curveDispersal.getChart().addXYSerie("Nekton Max Dispersal");
		curveDispersal.getChart().addXYSerie("Megaptera Mean Dispersal");
		curveDispersal.getChart().addXYSerie("Megaptera Max Dispersal");
		
		plot = curveDispersal.getChart().getChartPanel().getChart().getXYPlot();
		
		((XYLineAndShapeRenderer)plot.getRenderer()).setDrawSeriesLineAsPath(true);
		// shape of the curves
		BasicStroke meanStroke = new BasicStroke(1.f);
		BasicStroke maxStroke = new BasicStroke(1.f,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND,10.0f,new float[]{7.0f,
		        6.0f},0.0f);

		// PLANKTON
		plot.getRenderer().setSeriesPaint(0,Color.BLUE);
		plot.getRenderer().setSeriesPaint(1,Color.BLUE);
		plot.getRenderer().setSeriesStroke(0,meanStroke);
		plot.getRenderer().setSeriesStroke(1,maxStroke);

		// NEKTON
		plot.getRenderer().setSeriesPaint(2,Color.GREEN);
		plot.getRenderer().setSeriesPaint(3,Color.GREEN);
		plot.getRenderer().setSeriesStroke(2,meanStroke);
		plot.getRenderer().setSeriesStroke(3,maxStroke);

		// MEGAPTERA
		plot.getRenderer().setSeriesPaint(4,Color.MAGENTA);
		plot.getRenderer().setSeriesPaint(5,Color.MAGENTA);
		plot.getRenderer().setSeriesStroke(4,meanStroke);
		plot.getRenderer().setSeriesStroke(5,maxStroke);
	}
	@Override
	/** Use it for no graphs in the GUI */
	public void execute0() {}

	@Override
	/** Update each series with the corresponding data */
	public void execute() {
		super.execute();
		// curvePopSize.getChart().setData("Plankton ExportImport", RepastEssentials.GetTickCount(),
		// C_InspectorPopulationMarine.planktonExport);
		curveDispersal.getChart().setData("Plankton Mean Dispersal",RepastEssentials.GetTickCount(),
		        C_InspectorPopulationMarine.meanDispersalPlankton);
		curveDispersal.getChart().setData("Plankton Max Dispersal",RepastEssentials.GetTickCount(),
		        C_InspectorPopulationMarine.maxDispersalPlankton);
		curveDispersal.getChart().setData("Nekton Mean Dispersal",RepastEssentials.GetTickCount(),
		        C_InspectorPopulationMarine.meanDispersalNekton);
		curveDispersal.getChart().setData("Nekton Max Dispersal",RepastEssentials.GetTickCount(),
		        C_InspectorPopulationMarine.maxDispersalNekton);
		curveDispersal.getChart().setData("Megaptera Mean Dispersal",RepastEssentials.GetTickCount(),
		        C_InspectorPopulationMarine.meanDispersalMegaptera);
		curveDispersal.getChart().setData("Megaptera Max Dispersal",RepastEssentials.GetTickCount(),
		        C_InspectorPopulationMarine.maxDispersalMegaptera);
	}
}

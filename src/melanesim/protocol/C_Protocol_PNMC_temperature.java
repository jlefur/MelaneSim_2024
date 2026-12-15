package melanesim.protocol;

import java.awt.Dimension;
import java.util.Calendar;
import java.util.TimeZone;

import org.locationtech.jts.geom.Coordinate;

import data.C_Event;
import data.C_ReadRasterDouble;
import melanesim.C_ContextCreator;
import repast.simphony.context.Context;
import repast.simphony.valueLayer.GridValueLayer;
import thing.ground.C_SoilCellMarine;

/** Sea surface temperature displayed on top of nekton layers
 * @author Quoc-Kim BUI & Dan Moulinie 05.2026 */
public class C_Protocol_PNMC_temperature extends C_Protocol_PNMC_ship {
	//
	// FIELDS
	//
	protected GridValueLayer temperatureValueLayer;
	//
	// CONSTRUCTOR
	//
	/** Initialize temperature value layer with random values<br>
	 * Author Quoc-Kim BUI & Dan Moulinie 05.2026 */
	public C_Protocol_PNMC_temperature(Context<Object> ctxt) {
		super(ctxt);
		int gridWidth = this.landscape.dimension_Ucell.width, gridHeight = this.landscape.dimension_Ucell.height;
		// Use TEMPERATURE_GRID name so the existing scenario.xml nekton display finds this layer
		this.temperatureValueLayer = new GridValueLayer(TEMPERATURE_GRID,true,
		        new repast.simphony.space.grid.WrapAroundBorders(),gridWidth,gridHeight);
		for(int i = gridWidth-1; i>=0; i--) for(int j = gridHeight-1; j>=0; j--) this.temperatureValueLayer.set(
		        (int)(C_ContextCreator.randomGeneratorForDisplay.nextDouble()*13),i,j);
		context.addValueLayer(this.temperatureValueLayer);
	}
	//
	// OVERRIDEN METHOD
	//
	@Override
	/** Color the map in black as an alternate view of particles<br>
	 * Author J.Le Fur 10.2014 TODO JLF 2014.10 should be in presentation package ? */
	protected void blackMap() {
		super.blackMap();
		if(this.landscape!=null){
			for(int i = 0; i<this.landscape.getDimension_Ucell().getWidth(); i++) for(int j = 0; j<this.landscape
			        .getDimension_Ucell().getHeight(); j++){
				        C_SoilCellMarine cell = (C_SoilCellMarine)this.landscape.getGrid()[i][j];
				        if(!cell.isTerrestrial()) // marine area
				            this.temperatureValueLayer.set(BLACK_MAP_COLOR,i,j);
			        }
		}
	}
	@Override
	/** Read monthly sea surface temperature raster, map values (19-30.5°C) to colormap indices 1-12, mask terrestrial
	 * cells DATE EVENT X Y EVENT VALUES_1 VALUES_2 VALUES_3 17/07/2021 168.063 -23.406 Megaptera 2018-34350 F:J 00:13
	 * 09/11/2016 -14.431 16.4853 Human H0101_Ismaïla_S M:33:FALSE */
	public void manageOneEvent(C_Event event) {
		// Convert coordinates from degree to cell if any
		Coordinate coordinateCell_Ucs = null;
		if(event.whereX_Ucell==null){// then: 1) suppose that y is also null, 2) double are values in decimal degrees
			coordinateCell_Ucs = this.convertCoordinate_Ucs(event.whereX_Udouble,event.whereY_Udouble);
			event.whereX_Ucell = (int)coordinateCell_Ucs.x;
			event.whereY_Ucell = (int)coordinateCell_Ucs.y;
		}
		// Check if event within the domain
		if(coordinateCell_Ucs==null) coordinateCell_Ucs = new Coordinate(event.whereX_Ucell,event.whereY_Ucell);
		Dimension dim = this.landscape.getDimension_Ucell();
		if((coordinateCell_Ucs.x<dim.getWidth()) && (coordinateCell_Ucs.y<dim.getHeight())){
			switch(event.type){
				case TEMPERATURE_EVENT:
					C_SoilCellMarine marineCell = null;
					String url = RASTER_PATH_MELANESIA+"PNMC_temperatures_2021/temperature-2021";
					int imax = this.landscape.getDimension_Ucell().width;
					int jmax = this.landscape.getDimension_Ucell().height;
					int colorMapValue;
					Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
					calendar.setTime(event.when_Ucalendar);
					// Month of simulation begin in 0, we need to +1 the month value and put 0
					// before month value between 0 and 8
					if(calendar.get(Calendar.MONTH)<9) url = url+"0"+(calendar.get(Calendar.MONTH)+1);
					else url = url+(calendar.get(Calendar.MONTH)+1);
					double[][] matriceLue = C_ReadRasterDouble.doubleRasterLoader(url+".grd");
					for(int i = 0; i<imax; i++){
						for(int j = 0; j<jmax; j++){
							double value = matriceLue[i][j];
							marineCell = ((C_SoilCellMarine)this.landscape.getGrid()[i][j]);
							// classement des valeurs pour colorMap
							// temp min and max are 19. & 30.5, provide colormap values from 1 to 12
							colorMapValue = (int)value-18;
							if(marineCell.isTerrestrial()) this.temperatureValueLayer.set(0,i,j);
							else{
								this.temperatureValueLayer.set(colorMapValue,i,j);
								// Intégration de la valeur normalisée dans marine cells
								value = convertTo100(matriceLue[i][j],TEMPERATURE_MIN,TEMPERATURE_MAX);
								marineCell.setTemperature(value);
							}
						}
					}
					break;
			}
		}
		super.manageOneEvent(event);
	}
}

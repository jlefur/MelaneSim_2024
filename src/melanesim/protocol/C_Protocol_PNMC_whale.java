package melanesim.protocol;

import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import org.locationtech.jts.geom.Coordinate;

import data.C_Chronogram;
import data.C_Event;
import data.C_Parameters;
import melanesim.C_ContextCreator;
import repast.simphony.context.Context;
import thing.A_NDS;
import thing.C_Megaptera;
import thing.I_SituatedThing;
import thing.ground.C_SoilCellMarine;
import thing.ground.I_Container;

/** Sea surface temperature displayed on top of nekton layers Account for whales (Megaptera) JLF 06.2026
 * @author Quoc-Kim BUI & Dan Moulinie 05.2026 */
public class C_Protocol_PNMC_whale extends C_Protocol_PNMC_temperature {
	//
	// CONSTANTS
	//
	private int DEFAULT_CALF_AGE_Uday = 90;// 3 mois
	//
	// FIELDS
	//
	protected C_Chronogram whaleActivitiesChrono;
	protected ArrayList<String> whaleActivitiesList;
	protected TreeSet<C_Megaptera> whalesOutOfDomain = new TreeSet<C_Megaptera>();
	//
	// CONSTRUCTOR
	//
	/** Initialize temperature value layer with random values<br>
	 * Author Quoc-Kim BUI & Dan Moulinie 05.2026 */
	public C_Protocol_PNMC_whale(Context<Object> ctxt) {
		super(ctxt);
		this.chronogram = new C_Chronogram("/PNMC.megaptera.csv");
		this.whaleActivitiesChrono = new C_Chronogram(WHALE_ACTIVITY_CHRONO);
		this.whaleActivitiesList = this.whaleActivitiesChrono.getFullEvents_Ustring();
	}
	//
	// OVERRIDEN METHOD
	//
	@Override
	/** Breeding season for whales JLF 08.206 */
	protected void initFixedParameters() {
		C_Parameters.REPRO_START_Umonth = 7;
		C_Parameters.REPRO_END_Umonth = 10;
		super.initFixedParameters();
	}
	@Override
	public void initCalendar() { protocolCalendar.set(2021,Calendar.JUNE,16); }// for whale development
	@Override
	protected void initCargoShipsPopulation() {}
	@Override
	/** Specifically manage whales entering or leaving domain */
	public void step_Utick() {
		// Check whales leaving world
		List<A_NDS> agents = new ArrayList<>();
		for(Object obj:context.getObjects(A_NDS.class)) agents.add((A_NDS)obj);
		for(A_NDS oneAgent:agents) if(oneAgent instanceof C_Megaptera) whales_checkLeavingWorld((C_Megaptera)oneAgent);
		whales_checkReenter();// Manage whales reentering World
		super.step_Utick();
	}
	protected void whales_checkReenter() {
		List<C_Megaptera> whalesOut_tmp = new ArrayList<C_Megaptera>();
		for(C_Megaptera obj:this.whalesOutOfDomain) whalesOut_tmp.add(obj);
		for(C_Megaptera oneWhale:whalesOut_tmp){
			oneWhale.manageActivities();// check if whale has reentered or left domain
			if(oneWhale.hasEnteredDomain){
				this.whalesOutOfDomain.remove(oneWhale);
				this.contextualizeNewThingInContainer(oneWhale,oneWhale.retrieveMyHome());
				if(C_Parameters.VERBOSE)
				    A_Protocol.event("C_Protocol_PNMC_whale.step_Utick()",oneWhale.toString()+" has ENTERED domain",
				            isNotError);
				for(C_Megaptera follower:oneWhale.getFollowers()) //
				    if(this.whalesOutOfDomain.remove(follower)){
					    follower.hasEnteredDomain = true;
					    follower.hasLeftDomain = false;
					    this.contextualizeNewThingInContainer(follower,follower.retrieveMyHome());
					    follower.hasEnteredDomain = false;
					    follower.setEnergy_Ukcal(WHALE_ENERGY_Ukcal);
					    if(C_Parameters.VERBOSE)
					        A_Protocol.event("C_Protocol_PNMC_whale.step_Utick()",follower.toString()
					                +" has ENTERED domain",isNotError);
				    }
				oneWhale.hasEnteredDomain = false;
				oneWhale.setEnergy_Ukcal(WHALE_ENERGY_Ukcal);
				oneWhale.manageActivities();
			}
		}
	}
	protected void whales_checkLeavingWorld(C_Megaptera oneWhale) {
		if(oneWhale.hasLeftDomain && !this.whalesOutOfDomain.contains(oneWhale)){
			if(C_Parameters.VERBOSE)
			    A_Protocol.event("C_Protocol_PNMC_whale.step_Utick()",oneWhale.toString()+" has left domain",
			            isNotError);
			I_Container currentCell;// temp variable
			currentCell = oneWhale.getCurrentSoilCell();
			currentCell.agentLeaving((I_SituatedThing)oneWhale);
			oneWhale.discardCellTarget();
			oneWhale.setMyHome(currentCell);
			this.context.remove(oneWhale);
			this.whalesOutOfDomain.add((C_Megaptera)oneWhale);
			for(C_Megaptera follower:oneWhale.getFollowers()) if(!this.whalesOutOfDomain.contains(follower))// security
			{
				follower.hasEnteredDomain = false;
				follower.hasLeftDomain = true;
				whales_checkLeavingWorld(follower);
			}
		}
	}
	@Override
	/** Manage Whale events */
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
				case WHALE_EVENT:
					String[] whaleData = event.value2.split(EVENT_VALUE2_FIELD_SEPARATOR);
					String groupCode = whaleData[1];
					C_Megaptera oneWhale = new C_Megaptera(event.value1,whaleData[0],"tagged-"+groupCode);
					// oneWhale.seta_Tag(true);
					C_SoilCellMarine homeCell = (C_SoilCellMarine)this.landscape
					        .getGrid()[event.whereX_Ucell][event.whereY_Ucell];
					oneWhale.setMyHome(homeCell);
					contextualizeNewThingInContainer(oneWhale,homeCell);
					if(C_Parameters.VERBOSE)
					    A_Protocol.event("C_Protocol_PNMC_whale.step_Utick()",oneWhale.toString()+" has ENTERED domain",
					            isNotError);
					this.whales_initActivity(oneWhale);
					whales_manageFollowersGroups(oneWhale,groupCode);
					break;
			}
		}
		super.manageOneEvent(event);
	}
	//
	// METHODS
	//
	/** Use the activity list to initialize whale activities columns of the file are : ID X Y date time
	 * @author Sall 2020, Le Fur 2026 */
	public void whales_initActivity(C_Megaptera oneWhale) {
		String[] activities;
		for(int i = 0; i<this.whaleActivitiesChrono.getChronoLength(); i++){
			activities = this.whaleActivitiesList.get(i).split(CSV_FIELD_SEPARATOR);
			String whaleID = oneWhale.retrieveMyId();
			if(whaleID.equals(activities[2]))
			    oneWhale.addActivityList(//
			            this.convertCoordinate_Ucs(//
			                    Double.parseDouble(activities[3]),//
			                    Double.parseDouble(activities[4]))//
			            ,activities[0],activities[1]);
		}
		if(oneWhale.getActivityList().isEmpty())
		    A_Protocol.event("C_Protocol_PNMC_whale.whales_initActivity(): ",oneWhale+" has no activity list",isError);
		else{
			oneWhale.setDesire(NONE);
			oneWhale.manageActivities();
		}
	}
	protected void whales_manageFollowersGroups0(C_Megaptera oneWhale, String groupCode) {}
	protected void whales_manageFollowersGroups(C_Megaptera oneWhale, String groupCode) {
		String sex = oneWhale.testMale()?"M":"F";
		String alterSex = sex.equals("M")?"F":"M";
		String calfSex;
		C_Megaptera otherWhale;
		switch(groupCode){
			case "K":// K pair -> 1 male, 1 female
				otherWhale = whales_createFollower(oneWhale,alterSex,1);
				if(oneWhale.testMale()) whales_switchLeader(oneWhale,otherWhale);
				break;
			case "D":// D group of 4 -> 1 female + 3 males
				// if tracked whale male, then switch track to female
				if(oneWhale.testMale()){
					otherWhale = whales_createFollower(oneWhale,alterSex,0);// female
					for(int i = 1; i<3; i++) whales_createFollower(otherWhale,sex,i);
					whales_switchLeader(oneWhale,otherWhale);
				}
				else for(int i = 1; i<4; i++) whales_createFollower(oneWhale,alterSex,i);// three males
				break;
			case "H":// D group of 3 -> 1 female + 2 males
			case "C":// C group of 2 to 3 -> 1 female + 2 males
			case "J":// J competitor group (+ female) -> 1 female + 2 males
				// if tracked whale male, then switch track to female
				if(oneWhale.testMale()){
					otherWhale = whales_createFollower(oneWhale,alterSex,0);// female
					for(int i = 1; i<2; i++) whales_createFollower(otherWhale,sex,i);
					whales_switchLeader(oneWhale,otherWhale);
				}
				else for(int i = 1; i<3; i++) whales_createFollower(oneWhale,alterSex,i);// two males
				break;
			case "F":// F competitor group with female and calf - -> 1 female + 1 young (sex random) + 2 males
			case "E":// E female and calf with escort -> 1 female + 1 young (sex random) + 2 males
			case "A":// A female and calf in competitor group -> 1 female + 1 young (sex random) + 2 males
			case "B": // B escort of a female and calf -> 1 female + 2 males
				// if tracked whale male, then switch track to female
				if(oneWhale.testMale()){
					otherWhale = whales_createFollower(oneWhale,alterSex,0);// female
					for(int i = 1; i<2; i++) whales_createFollower(otherWhale,sex,i);
					whales_switchLeader(oneWhale,otherWhale);
				}
				else for(int i = 1; i<3; i++) whales_createFollower(oneWhale,alterSex,i);// two males
				// create calf
				calfSex = C_ContextCreator.randomGeneratorForGameteAndSexSelection.nextDouble()<0.5?"M":"F";
				whales_createFollower(oneWhale,calfSex,999);
				break;
			case "I":// I female and calf -> 1 female + 1 young (sex random)
				calfSex = C_ContextCreator.randomGeneratorForGameteAndSexSelection.nextDouble()<0.5?"M":"F";
				whales_createFollower(oneWhale,calfSex,999);
				break;
			case "G":// G solitary -> 1 do nothing
				break;
		}
	}
	/** Transfer tracked activities and leadership from tagged male to female */
	protected void whales_switchLeader(C_Megaptera male, C_Megaptera female) {
		female.setActivityList(male.getActivityList());
		male.setActivityList(new TreeMap<String,Coordinate>());
		female.setDesire(NONE);// no decision process for tracked whales
		male.setDesire("");
		female.getFollowers().add(male);
		male.getFollowers().remove(female);
		female.setTarget(null);// Remove former leader as target
		male.setTarget(female);
		female.setMyName(female.retrieveMyName()+"_switched");
		male.setMyName(male.retrieveMyName()+"_switched");
	}
	/** index == 999 means calf */
	protected C_Megaptera whales_createFollower(C_Megaptera oneWhale, String sex, int index) {
		C_Megaptera otherWhale;
		if(index==999) otherWhale = new C_Megaptera(oneWhale.retrieveMyId()+"_"+index,sex,"follower");// Create calf
		else otherWhale = new C_Megaptera(oneWhale.retrieveMyId()+"_"+index,sex,"follower");
		// configure otherWhale
		oneWhale.getFollowers().add(otherWhale);
		otherWhale.setMyHome(oneWhale.getCurrentSoilCell());
		otherWhale.setTarget(oneWhale);
		contextualizeNewThingInContainer(otherWhale,(C_SoilCellMarine)oneWhale.getCurrentSoilCell());
		// set calf age
		if(index==999){
			otherWhale.setAge_Uday(DEFAULT_CALF_AGE_Uday);
			otherWhale.setSexualMature(false);
		}
		return otherWhale;
	}
}

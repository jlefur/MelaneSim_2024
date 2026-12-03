package thing;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.TreeMap;
import java.util.TreeSet;

import org.locationtech.jts.geom.Coordinate;

import data.constants.I_ConstantPNMC;
import melanesim.protocol.A_Protocol;
import repast.simphony.valueLayer.GridValueLayer;
import thing.dna.I_DiploidGenome;
import thing.dna.species.C_GenomeMegaptera;
import thing.ground.C_SoilCellMarine;
/** @author JLF 06-12.2026 */
public class C_Megaptera extends A_Amniote implements I_MarineActor, I_ConstantPNMC {
	//
	// FIELD
	//
	private TreeMap<String,Coordinate> activityList = new TreeMap<String,Coordinate>();
	private TreeSet<C_Megaptera> followers = new TreeSet<C_Megaptera>();
	protected static GridValueLayer MyvalueLayer;
	//
	// CONSTRUCTOR
	//
	private C_Megaptera(I_DiploidGenome genome) {
		super(new C_GenomeMegaptera());
		this.setAge_Uday(1.);
		this.energy_Ukcal = WHALE_ENERGY_Ukcal;
	}
	public C_Megaptera(String myID,String sex,String tagged) {
		this(new C_GenomeMegaptera());
		this.setMyName("whale."+sex+"-"+tagged+NAMES_SEPARATOR+myID);
		if(sex.equals("M")) this.setMale(true);
		else this.setMale(false);
		this.setAge_Uday(4380.);// 12 years TODO jlf 06.2026 number in source age at creation adult whales
		this.sexualMature = true;
		// if(C_Parameters.VERBOSE)
		A_Protocol.event("C_Megaptera.C_Megaptera(): ",this.toString()+" CREATED",isNotError);
	}
	//
	// OVERRIDEN METHODS
	//
	/** Do nothing */
	@Override
	protected boolean processTarget() {
		this.actionWander();
		return true;
	}
	@Override
	public String getDesire() {
	    if (!this.activityList.isEmpty()) return NONE;
	    else return super.getDesire();
	}
	@Override
	public boolean actionMateWithMale(I_ReproducingThing male) { return false; }
	@Override
	public void step_Utick() {
		if(this.activityList.isEmpty() && this.target==null){
			// TODO number in source JLF 09.2026 in nov. all whales are back to Antarctica
			if(A_Protocol.protocolCalendar.get(Calendar.MONTH)==10) this.MarkAsLeftDomain();
		}
		if(!this.hasLeftDomain) super.step_Utick();
		this.manageActivities();
	}
	/** Do not remove reference to megaptera target<br>
	 * jlf 12.2026 */
	@Override
	public void discardTarget() {
		if((this.target!=null) && !(this.target instanceof C_Megaptera)) super.discardTarget();
	}
	/** Wander with slow factor JLF 02.2018 */
	@Override
	public void actionWander() {
		this.setNewRandomMove(this.speed_UmeterByTick);
//		this.setNewRandomMove(this.speed_UmeterByTick/SLOW_FACTOR);
		this.actionMove();
	}
	@Override
	protected void checkDanger() {}
	@Override
	public A_Animal giveBirth(I_DiploidGenome genome) { return new C_Megaptera(genome); }
	@Override
	public void discardThis() {
		this.activityList = null;
		super.discardThis();
	}
	//
	// SPECIFIC METHODS
	//
	public void MarkAsLeftDomain() {
		// is out of domain; switch tags in/out
		this.hasLeftDomain = true;
		for(A_Animal follower:this.followers){
			follower.hasLeftDomain = true;
			follower.hasEnteredDomain = false;
		}
		// if a male is tagged and targets a follower female 11.2026
		if(this.target instanceof C_Megaptera) ((C_Megaptera)this.target).MarkAsLeftDomain();
		this.hasEnteredDomain = false;
	}
	/** Whales leaving domain have to remove their cell target but not the whale they target if any */
	public void discardCellTarget() {
		if(!(this.target instanceof C_Megaptera)) this.discardTarget();
		// {
		// if(!((A_VisibleAgent)this.target).animalsTargetingMe.remove(this))
		// A_Protocol.event("C_Megaptera.discardCellTarget()","could not remove ref. to "+this+" in "+this.target,
		// isError);
		// this.target = null;// continue anyway
		// } // else target is already null
	}
	/** Declare the temperature valueLayer
	 * @author JLF 07.2026 */
	public static void init(GridValueLayer valueLayer) { MyvalueLayer = valueLayer; }
	public void addActivityList(Coordinate location, String date, String time) {
		String iMonth = date.substring(3,5);
		String iDay = date.substring(0,2);
		String dateKey = iMonth+iDay+"-"+time;
		this.activityList.put(dateKey,location);
	}
	/** Move the tracked whale<br>
	 * @author MS 08.2021, JLF 07.2026, chatGPT 11.2026 */
	public void manageActivities() {
		int targetX, targetY;
		for(String key:this.retrieveCurrentActivityKeys()){
			Coordinate target = this.activityList.get(key);
			targetX = (int)target.getX();
			targetY = (int)target.getY();
			// If within domain
			if(targetX>=0 && targetX<A_VisibleAgent.myLandscape.getDimension_Ucell().getWidth() && targetY>=0
			        && targetY<A_VisibleAgent.myLandscape.getDimension_Ucell().getHeight()){
				if(this.hasLeftDomain){ // reentering the domain (switch tags in/out)
					this.hasEnteredDomain = true;
					for(A_Animal follower:this.animalsTargetingMe){
						follower.hasLeftDomain = false;
						follower.hasEnteredDomain = true;
					}
					this.hasLeftDomain = false;
					return;// Let the protocol reinsert the whale before resuming activities
				}
				else{ // if within domain
					A_VisibleAgent.myLandscape.moveToLocation(this,target);
					A_VisibleAgent.myLandscape.translate(this,new Coordinate(.01,.01));// Position whale in its cell
					this.setTarget((C_SoilCellMarine)A_VisibleAgent.myLandscape.getGrid()[targetX][targetY]);
					C_Megaptera.MyvalueLayer.set(BLACK_MAP_COLOR,this.currentSoilCell.retrieveLineNo(),
					        this.currentSoilCell.retrieveColNo());
					A_VisibleAgent.myLandscape.getValueLayer().set(BLACK_MAP_COLOR,this.currentSoilCell
					        .retrieveLineNo(),this.currentSoilCell.retrieveColNo());
					this.computeMaxDispersalDistance_Umeter();
				}
			}
			else MarkAsLeftDomain(); // is out of domain; switch tags in/out
		}
	}
	//
	// SETTERS and GETTERS
	//
	public void setActivityList(TreeMap<String,Coordinate> actList) { this.activityList = actList; }
	public TreeMap<String,Coordinate> getActivityList() { return activityList; }

	public TreeSet<C_Megaptera> getFollowers() { return followers; }
	public void setFollowers(TreeSet<C_Megaptera> followers) { this.followers = followers; }

	public String retrieveMyId() { return this.myName.split(NAMES_SEPARATOR,2)[1]; }

	/** Retrieve annual activities occurring during the current tick */
	private List<String> retrieveCurrentActivityKeys() {
		Calendar currentDate = A_Protocol.protocolCalendar;
		Calendar previousDate = A_Protocol.previousProtocolCalendar;

		SimpleDateFormat format = new SimpleDateFormat("MMdd-HH:mm");
		format.setTimeZone(currentDate.getTimeZone());

		String previousKey = format.format(previousDate.getTime());
		String currentKey = format.format(currentDate.getTime());

		List<String> keys = new ArrayList<String>();

		if(previousDate.get(Calendar.YEAR)==currentDate.get(Calendar.YEAR)){
			keys.addAll(this.activityList.subMap(previousKey,false,currentKey,true).keySet());
		}
		else{
			// Year transition
			keys.addAll(this.activityList.tailMap(previousKey,false).keySet());
			keys.addAll(this.activityList.headMap(currentKey,true).keySet());
		}
		return keys;
	}
	@Override
	public DriverType getTypeActeur() { return DriverType.WHALE; }
}

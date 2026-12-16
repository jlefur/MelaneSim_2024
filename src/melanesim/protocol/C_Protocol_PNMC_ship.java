package melanesim.protocol;

import java.util.ArrayList;
import java.util.List;

import repast.simphony.context.Context;
import thing.A_NDS;
import thing.A_VisibleAgent;
import thing.C_Ship_cargo;
import thing.dna.C_GenomeAnimalia;
import thing.ground.C_SoilCellMarine;
import thing.ground.I_Container;

/** Various types of ships navigating within the landscape
 * @author J.Le Fur 10.2025 */
public class C_Protocol_PNMC_ship extends C_Protocol_PNMC_nekton {
	//
	// CONSTRUCTOR
	//
	public C_Protocol_PNMC_ship(Context<Object> ctxt) { super(ctxt); }
	//
	// SPECIFIC METHODS
	//
	public C_Ship_cargo createCargoShip() { return new C_Ship_cargo(new C_GenomeAnimalia()); }
	//
	// OVERRIDEN METHOD
	//
	@Override
	/** Specifically manage ships bouncing at the limits and whales entering or leaving domain */
	public void step_Utick() {
		List<A_NDS> agents = new ArrayList<>();
		for(Object obj:context.getObjects(A_NDS.class)) agents.add((A_NDS)obj);
		for(A_NDS oneAgent:agents){
			// Manage ships bouncing World limits
			if(oneAgent instanceof C_Ship_cargo){
				if(((C_SoilCellMarine)((A_VisibleAgent)oneAgent).getCurrentSoilCell()).isTerrestrial()){
					oneAgent.setDead(true);
					C_Ship_cargo newCargo = createCargoShip();
					this.contextualizeNewThingInContainer(newCargo,(I_Container)newCargo.getTarget());
					newCargo.setNewTarget();
				}
			}
		}
		super.step_Utick();
	}
	@Override
	protected void initPopulations() {
		super.initPopulations();
		this.initCargoShipsPopulation();
	}
	/** Add cargo ship at any end of the main corridor - JLF 10.2025 */
	protected void initCargoShipsPopulation() {
		for(int i = 1; i<=CARGO_POPULATION; i++){
			C_Ship_cargo cargo = createCargoShip();
			this.contextualizeNewThingInContainer(cargo,(I_Container)cargo.getTarget());
			cargo.setNewTarget();
		}
		System.out.println("C_Protocol_PNMC_ship.init: Population of "+CARGO_POPULATION
		        +" cargo ship(s) created and positioned");
	}
}

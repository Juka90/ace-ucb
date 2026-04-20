package ba.unicredit.direct.channels;


import java.util.List;

import com.ibm.broker.javacompute.MbJavaComputeNode;
import com.ibm.broker.plugin.MbException;
import com.ibm.broker.plugin.MbMessage;
import com.ibm.broker.plugin.MbMessageAssembly;
import com.ibm.broker.plugin.MbOutputTerminal;
import com.ibm.broker.plugin.MbUserException;
import com.ibm.broker.plugin.MbElement;
import com.ibm.broker.plugin.MbJSON;


public class DirectChannelsUCB_WS_JavaCompute extends MbJavaComputeNode {

	private static String RULE_GROUP_REF = "ruleGroupRef";
	private static String PARAMETERS = "parameters";
	private static String KEY = "key";
	private static String VALUE = "value";

	public void evaluate(MbMessageAssembly inAssembly) throws MbException {
		MbOutputTerminal out = getOutputTerminal("out");
		@SuppressWarnings("unused")
		MbOutputTerminal alt = getOutputTerminal("alternate");

		MbMessage inMessage = inAssembly.getMessage();
		MbMessageAssembly outAssembly = null;
		try {
			// create new message as a copy of the input
			MbMessage outMessage = new MbMessage(inMessage);
			outAssembly = new MbMessageAssembly(inAssembly, outMessage);
			// ----------------------------------------------------------
			// Add user code below

			MbElement ruleEngineRequest = inMessage.getRootElement().getLastChild().getLastChild().getFirstChild();
			String listGroupRef =  ruleEngineRequest.getFirstElementByPath(RULE_GROUP_REF).getValueAsString();

			@SuppressWarnings("unchecked")
			List<MbElement> parameters = (List<MbElement>) ruleEngineRequest.evaluateXPath(PARAMETERS);
			MbElement jsonElement = outMessage.getRootElement().createElementAsLastChild(MbJSON.PARSER_NAME);
			MbElement paymentElements = jsonElement.createElementAsLastChild(MbJSON.OBJECT, MbJSON.DATA_ELEMENT_NAME, null);

			paymentElements.createElementAsLastChild(
					MbElement.TYPE_NAME_VALUE, 
					RULE_GROUP_REF, 
					listGroupRef);

			for (MbElement parameter : parameters) {

				MbElement keyElement = parameter.getFirstChild();
				MbElement valueElement = parameter.getLastChild();

				if ( (keyElement != null && keyElement.getName().equals(KEY)) && 
						(valueElement != null && valueElement.getName().equals(VALUE)) ) {

					paymentElements.createElementAsLastChild(
							MbElement.TYPE_NAME_VALUE, 
							keyElement.getValueAsString(), 
							valueElement.getValueAsString());
				}
			}

			// IP ADDRESS
			/*
			MbElement ipAddress = paymentElements.getFirstElementByPath("ip_address");
			if (ipAddress !=null ) {
				String ip = Helper.GetValidIPAddress(ipAddress.getValueAsString());
				paymentElements.getFirstElementByPath("ip_address").setValue(ip);			
			}
			*/

			// GEO
			MbElement gpsLocation = paymentElements.getFirstElementByPath("geo_distance");
			if (gpsLocation !=null && gpsLocation.getValue() !=null && gpsLocation.getValueAsString().contains(",")) {	
				this.createGeoLocationMbElement(
						paymentElements, 
						gpsLocation.getValueAsString());

			}

			// End of user code
			// ----------------------------------------------------------
		} catch (MbException e) {
			// Re-throw to allow Broker handling of MbException
			throw e;
		} catch (RuntimeException e) {
			// Re-throw to allow Broker handling of RuntimeException
			throw e;
		} catch (Exception e) {
			// Consider replacing Exception with type(s) thrown by user code
			// Example handling ensures all exceptions are re-thrown to be handled in the flow
			throw new MbUserException(this, "evaluate()", "", "", e.toString(), null);
		}
		// The following should only be changed
		// if not propagating message to the 'out' terminal
		out.propagate(outAssembly);

	}

	private void createGeoLocationMbElement(MbElement paymentElements, String gpsLatitudeAndLongitude) throws MbException {
		String[] latitudeAndLongitude = gpsLatitudeAndLongitude.split(",");

		paymentElements.createElementAsLastChild(MbElement.TYPE_NAME_VALUE, "geoLocationLatitude", latitudeAndLongitude[0].trim());
		paymentElements.createElementAsLastChild(MbElement.TYPE_NAME_VALUE, "geoLocationLongitude",latitudeAndLongitude[1].trim());

	}

	/**
	 * onPreSetupValidation() is called during the construction of the node
	 * to allow the node configuration to be validated.  Updating the node
	 * configuration or connecting to external resources should be avoided.
	 *
	 * @throws MbException
	 */
	@Override
	public void onPreSetupValidation() throws MbException {
	}

	/**
	 * onSetup() is called during the start of the message flow allowing
	 * configuration to be read/cached, and endpoints to be registered.
	 *
	 * Calling getPolicy() within this method to retrieve a policy links this
	 * node to the policy. If the policy is subsequently redeployed the message
	 * flow will be torn down and reinitialized to it's state prior to the policy
	 * redeploy.
	 *
	 * @throws MbException
	 */
	@Override
	public void onSetup() throws MbException {
	}

	/**
	 * onStart() is called as the message flow is started. The thread pool for
	 * the message flow is running when this method is invoked.
	 *
	 * @throws MbException
	 */
	@Override
	public void onStart() throws MbException {
	}

	/**
	 * onStop() is called as the message flow is stopped. 
	 *
	 * The onStop method is called twice as a message flow is stopped. Initially
	 * with a 'wait' value of false and subsequently with a 'wait' value of true.
	 * Blocking operations should be avoided during the initial call. All thread
	 * pools and external connections should be stopped by the completion of the
	 * second call.
	 *
	 * @throws MbException
	 */
	@Override
	public void onStop(boolean wait) throws MbException {
	}

	/**
	 * onTearDown() is called to allow any cached data to be released and any
	 * endpoints to be deregistered.
	 *
	 * @throws MbException
	 */
	@Override
	public void onTearDown() throws MbException {
	}

}

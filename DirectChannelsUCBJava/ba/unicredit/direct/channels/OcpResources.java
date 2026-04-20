package ba.unicredit.direct.channels;

public class OcpResources {

	private static final String DIRECT_CHANNELS_ACE_UCB_CONTRA_WS_ENDPOINT_CM = "DIRECT_CHANNELS_ACE_UCB_CONTRA_WS_ENDPOINT_CM";

	public static String GetContraRuleEngine(){	
		String result = System.getenv(DIRECT_CHANNELS_ACE_UCB_CONTRA_WS_ENDPOINT_CM);
	//	String result = " http://wastest4.zbo:19303/contra-rule-engine/ws/RuleEngine.wsdl";
		if (result != null && !result.isEmpty()) {
			return result;
		} return "";
	}
}

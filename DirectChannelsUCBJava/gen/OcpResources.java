package gen;

public class OcpResources {

	private static final String DIRECT_CHANNELS_ACE_UCB_CONTRA_WS_ENDPOINT_CM = "DIRECT_CHANNELS_ACE_UCB_CONTRA_WS_ENDPOINT_CM";

	public static String GetContraRuleEngine(){	
		String result = System.getenv(DIRECT_CHANNELS_ACE_UCB_CONTRA_WS_ENDPOINT_CM);
		if (result != null && !result.isEmpty()) {
			return result;
		} return "";
	}
}

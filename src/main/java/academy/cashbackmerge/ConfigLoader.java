package academy.cashbackmerge;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;

public class ConfigLoader {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static CampaignConfig loadConfig(File file) throws IOException {
        CampaignConfig campaignConfig = objectMapper.readValue(file, CampaignConfig.class);
        campaignConfig.validate();
        return campaignConfig;
    }
}

package academy.cashbackmerge.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.io.IOException;

public final class ConfigLoader {
    private ConfigLoader() {}

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static CampaignConfig loadConfig(File file) throws IOException {
        CampaignConfig campaignConfig = OBJECT_MAPPER.readValue(file, CampaignConfig.class);
        campaignConfig.validate();
        return campaignConfig;
    }
}

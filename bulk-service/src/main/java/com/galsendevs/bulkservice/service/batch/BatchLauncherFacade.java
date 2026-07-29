package com.galsendevs.bulkservice.service.batch;

import java.util.Map;

public interface BatchLauncherFacade {
    BatchLaunchResult launch(String batchName, Map<String, Object> parameters);
}

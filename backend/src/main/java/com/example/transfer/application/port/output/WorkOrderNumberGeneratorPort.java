package com.example.transfer.application.port.output;

import java.time.Instant;

public interface WorkOrderNumberGeneratorPort {
	String nextOtNumber(Instant now);
}


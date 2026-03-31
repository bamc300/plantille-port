package com.example.transfer.infrastructure.adapter.output.security;

import com.example.transfer.application.port.output.CurrentUserPort;
import org.springframework.security.core.context.SecurityContextHolder;

public class SpringSecurityCurrentUserAdapter implements CurrentUserPort {
	@Override
	public String username() {
		var auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null) {
			return "system";
		}
		var name = auth.getName();
		if (name == null || name.isBlank()) {
			return "system";
		}
		return name;
	}
}


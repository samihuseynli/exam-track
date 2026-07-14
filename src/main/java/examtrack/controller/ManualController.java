package examtrack.controller;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/u/manual")
public class ManualController {

    @GetMapping("/")
    public String manual() {
		var authority = SecurityContextHolder.getContext().getAuthentication();
		if(!authority.isAuthenticated()) {
			return "userManual/user_manual";
		}

		var institutionManual = authority.getAuthorities().stream()
			.anyMatch(a ->{
				var auth = a.getAuthority();
				return auth.equals("ROLE_INSTITUTION") || auth.equals("ROLE_ADMIN");
			});

		if(institutionManual) {
			return "userManual/institution_manual";
		}
		return "userManual/user_manual";
    }
}

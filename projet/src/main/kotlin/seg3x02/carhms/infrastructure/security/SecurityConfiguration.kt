package seg3x02.carhms.infrastructure.security

import jakarta.servlet.http.HttpServletResponse
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import org.springframework.security.core.userdetails.UsernameNotFoundException
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder
import org.springframework.security.web.SecurityFilterChain
import org.springframework.security.web.csrf.CookieCsrfTokenRepository
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler
import org.springframework.stereotype.Component
import seg3x02.carhms.application.services.UserContext
import seg3x02.carhms.domain.Email
import seg3x02.carhms.domain.authentication.Principal
import seg3x02.carhms.domain.authentication.Role
import seg3x02.carhms.domain.hikersorganizers.HikerRepository
import seg3x02.carhms.infrastructure.persistence.repository.AdministratorRepository

@Configuration
class SecurityConfiguration {
    @Bean
    fun passwordEncoder() = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8()

    @Bean
    fun accounts(hikers: HikerRepository, administrators: AdministratorRepository) = UserDetailsService { username ->
        val email = runCatching { Email.of(username) }.getOrElse { throw UsernameNotFoundException("Invalid credentials") }
        val hiker = hikers.find(email) ?: throw UsernameNotFoundException("Invalid credentials")
        val admin = administrators.existsById(email.value)
        User.withUsername(email.value).password(hiker.passwordHash)
            .roles(if (admin) Role.ADMINISTRATOR.name else Role.HIKER.name).build()
    }

    @Bean
    fun security(http: HttpSecurity): SecurityFilterChain = http
        .csrf {
            it.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                .csrfTokenRequestHandler(CsrfTokenRequestAttributeHandler())
        }
        .authorizeHttpRequests {
            it.requestMatchers(HttpMethod.GET, "/api/session", "/api/hikes").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/login", "/api/logout", "/api/hikers").permitAll()
                .requestMatchers("/api/admin/**").hasRole(Role.ADMINISTRATOR.name)
                .requestMatchers(HttpMethod.POST, "/api/hikes", "/api/hikes/*/registrations").hasRole(Role.HIKER.name)
                .requestMatchers(HttpMethod.DELETE, "/api/hikes/*/registrations").hasRole(Role.HIKER.name)
                .requestMatchers(HttpMethod.GET, "/api/me/registrations", "/api/hikes/full").hasRole(Role.HIKER.name)
                .anyRequest().authenticated()
        }
        .exceptionHandling {
            it.authenticationEntryPoint { _, response, _ -> response.status = HttpServletResponse.SC_UNAUTHORIZED }
                .accessDeniedHandler { _, response, _ -> response.status = HttpServletResponse.SC_FORBIDDEN }
        }
        .requestCache { it.disable() }
        .formLogin {
            it.loginProcessingUrl("/api/login").usernameParameter("email")
                .successHandler { _, response, _ -> response.status = HttpServletResponse.SC_NO_CONTENT }
                .failureHandler { _, response, _ -> response.status = HttpServletResponse.SC_UNAUTHORIZED }
        }
        .logout {
            it.logoutUrl("/api/logout").deleteCookies("JSESSIONID")
                .logoutSuccessHandler { _, response, _ -> response.status = HttpServletResponse.SC_NO_CONTENT }
        }
        .build()
}

@Component
class SpringUserContext : UserContext {
    private val system = ThreadLocal<Boolean>()

    override fun current(): Principal? {
        if (system.get() == true) return Principal(null, setOf(Role.SYSTEM))
        val authentication = SecurityContextHolder.getContext().authentication ?: return null
        val user = authentication.principal as? org.springframework.security.core.userdetails.UserDetails ?: return null
        val roles = Role.entries.filter { role -> user.authorities.any { it.authority == "ROLE_${role.name}" } }.toSet()
        return Principal(Email.of(user.username), roles)
    }

    fun <T> asSystem(action: () -> T): T {
        system.set(true)
        return try { action() } finally { system.remove() }
    }
}

package erp;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.http.HttpStatus;
import java.util.List;
@Configuration class Security {
 @Bean SecurityFilterChain chain(HttpSecurity http,@Value("${app.admin-email}") String admin) throws Exception {
  return http.authorizeHttpRequests(a->a.requestMatchers("/","/index.html","/assets/**","/error","/oauth2/**","/login/**").permitAll().requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().authenticated())
  .csrf(c->c.csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse()).csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
  .exceptionHandling(e->e.defaultAuthenticationEntryPointFor(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED),r->r.getRequestURI().startsWith("/api/")))
  .oauth2Login(o->o.defaultSuccessUrl("/",true).userInfoEndpoint(u->u.oidcUserService(req->{var user=new OidcUserService().loadUser(req); if(!Boolean.TRUE.equals(user.getEmailVerified())) throw new org.springframework.security.oauth2.core.OAuth2AuthenticationException("unverified_email"); return new DefaultOidcUser(List.of(new SimpleGrantedAuthority(user.getEmail().equalsIgnoreCase(admin)?"ROLE_ADMIN":"ROLE_USER")),user.getIdToken(),user.getUserInfo());})))
  .logout(l->l.logoutSuccessUrl("/")).build();
 }
}

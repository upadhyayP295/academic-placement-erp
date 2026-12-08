package erp;
import java.util.*;
import java.math.BigDecimal;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@RestController @RequestMapping("/api")
class Api {
 private final JdbcTemplate db;
 Api(JdbcTemplate db){this.db=db;}
 @GetMapping("/me") Map<String,Object> me(@AuthenticationPrincipal OidcUser u,CsrfToken csrf){return Map.of("email",u.getEmail(),"admin",u.getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_ADMIN")),"csrf",csrf.getToken());}
 @GetMapping("/options") Map<String,Object> options(){return Map.of("organisations",db.queryForList("SELECT * FROM organisations ORDER BY name"),"domains",db.queryForList("SELECT * FROM domains ORDER BY name"),"specialisations",db.queryForList("SELECT * FROM specialisations ORDER BY name"));}
 @GetMapping("/offers") List<Map<String,Object>> offers(){var rows=db.queryForList("SELECT o.*,g.name AS organisation FROM offers o JOIN organisations g ON g.id=o.organisation_id ORDER BY o.id DESC"); for(var row:rows){row.put("domains",db.queryForList("SELECT d.name FROM domains d JOIN offer_domains x ON x.domain_id=d.id WHERE x.offer_id=? ORDER BY d.name",String.class,row.get("id")));row.put("specialisations",db.queryForList("SELECT s.name FROM specialisations s JOIN offer_specialisations x ON x.specialisation_id=s.id WHERE x.offer_id=? ORDER BY s.name",String.class,row.get("id")));row.remove("created_by");}return rows;}
 record Offer(Integer organisationId,List<Integer> domainIds,List<Integer> specialisationIds,BigDecimal minGrade,Integer maxIntake){}
 private void bad(String msg){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,msg);}
 private void exists(String table,Integer id){if(id==null || db.queryForObject("SELECT COUNT(*) FROM "+table+" WHERE id=?",Integer.class,id)==0) bad("Unknown "+table+" selection");}
 private Set<Integer> validate(String table,List<Integer> ids){Set<Integer> set=new LinkedHashSet<>();if(ids!=null)for(Integer id:ids){exists(table,id);set.add(id);}return set;}
 @PostMapping("/admin/offers") @Transactional Map<String,Object> create(@RequestBody Offer o,@AuthenticationPrincipal OidcUser u){
 exists("organisations",o.organisationId());var domains=validate("domains",o.domainIds());var specs=validate("specialisations",o.specialisationIds());
 if(o.minGrade()!=null && (o.minGrade().compareTo(BigDecimal.ZERO)<0 || o.minGrade().compareTo(BigDecimal.TEN)>0 || o.minGrade().stripTrailingZeros().scale()>2)) bad("Minimum grade must be 0 to 10 with at most two decimal places");
 if(o.maxIntake()!=null && o.maxIntake()<1) bad("Maximum intake must be positive");
 var key=new GeneratedKeyHolder();db.update(c->{var p=c.prepareStatement("INSERT INTO offers(organisation_id,min_grade,max_intake,created_by) VALUES(?,?,?,?)",new String[]{"id"});p.setObject(1,o.organisationId());p.setBigDecimal(2,o.minGrade());p.setObject(3,o.maxIntake());p.setString(4,u.getEmail());return p;},key);long id=Objects.requireNonNull(key.getKey()).longValue();
 for(int d:domains)db.update("INSERT INTO offer_domains VALUES (?,?)",id,d);for(int s:specs)db.update("INSERT INTO offer_specialisations VALUES (?,?)",id,s);return Map.of("id",id,"message","Placement offer created");}
}

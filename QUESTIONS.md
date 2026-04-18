# TP1 — Réponses aux Questions de Réflexion

## Partie 8 — Questions

---

### Q1. Quelle est la différence entre `@RestController` et `@Controller` ?

| | `@Controller` | `@RestController` |
|-|--------------|------------------|
| **Composition** | Annotation simple | Équivalent à `@Controller` + `@ResponseBody` |
| **Retour par défaut** | Une vue (template HTML, JSP…) | Données sérialisées directement en JSON/XML dans le corps de la réponse |
| **Usage typique** | Applications web MVC avec rendu côté serveur | APIs REST, microservices |

`@RestController` ajoute implicitement `@ResponseBody` sur chaque méthode, ce qui indique à Spring de sérialiser la valeur de retour (via Jackson) et de l'écrire directement dans le corps HTTP — sans passer par un moteur de vue.

**Exemple :**
```java
// @Controller → doit retourner un nom de vue OU annoter chaque méthode avec @ResponseBody
@Controller
public class PageController {
    @GetMapping("/home")
    public String home() {
        return "home"; // résout "home.html"
    }
}

// @RestController → retourne directement du JSON
@RestController
public class StudentController {
    @GetMapping("/api/students")
    public List<StudentDTO> getAll() {
        return ...; // sérialisé en JSON automatiquement
    }
}
```

---

### Q2. Quel est l'intérêt des DTOs (Data Transfer Objects) ?

Un DTO est un objet simple utilisé pour transporter des données entre les couches de l'application, notamment entre le contrôleur et le client HTTP.

**Problèmes résolus par les DTOs :**

1. **Découplage** — L'entité JPA est liée à la base de données (annotations `@Entity`, `@Column`, etc.). Exposer l'entité directement dans l'API crée un couplage fort entre la couche persistance et l'API publique. Un changement de schéma BDD impacte alors directement le contrat d'API.

2. **Sécurité** — Certains champs de l'entité ne doivent pas être exposés (mot de passe hashé, données internes…). Le DTO permet de choisir précisément ce qui est visible.

3. **Personnalisation de la réponse** — Le DTO peut agréger des informations calculées. Dans ce TP, `StudentDTO` expose `courseCount` (nombre de cours) plutôt que la liste complète des cours.

4. **Éviter les références circulaires** — Sans DTO, une relation bidirectionnelle (`Student ↔ Course`) provoquerait une boucle infinie lors de la sérialisation JSON.

```java
// Entité (couche persistance)
@Entity
public class Student {
    @ManyToMany
    private List<Course> courses; // relation JPA complexe
}

// DTO (couche API)
public class StudentDTO {
    private Long id;
    private String name;
    private String email;
    private int courseCount; // donnée calculée, simple à consommer
}
```

---

## Questions supplémentaires (Page 4)

---

### Q3. À quoi sert `@Transactional` ?

`@Transactional` est une annotation Spring (et JPA) qui délimite une **transaction de base de données**.

- Toutes les opérations SQL exécutées à l'intérieur d'une méthode annotée `@Transactional` font partie de la même transaction.
- Si une exception est levée (non checkée), la transaction est automatiquement **rollback** (annulée).
- Si tout se passe bien, la transaction est **committée** (validée) à la fin de la méthode.

**Cas d'usage typiques :**
```java
@Transactional
public void transfererCours(Long sourceId, Long cibleId, Long coursId) {
    Student source = studentRepository.findById(sourceId).orElseThrow(...);
    Student cible  = studentRepository.findById(cibleId).orElseThrow(...);

    source.getCourses().remove(cours);
    cible.getCourses().add(cours);

    // Si une exception survient ici, les deux modifications sont annulées ensemble
    studentRepository.save(source);
    studentRepository.save(cible);
}
```

Sans `@Transactional`, chaque `save()` serait sa propre transaction indépendante → risque d'incohérence en cas d'erreur entre les deux.

> **Note :** Les méthodes des `JpaRepository` sont déjà transactionnelles par défaut. `@Transactional` est surtout utile dans les méthodes de service qui combinent plusieurs opérations.

---

### Q4. Différence entre `findById()` et `getById()` (ou `getReferenceById()`)

| | `findById(id)` | `getReferenceById(id)` (ancien `getById`) |
|-|---------------|------------------------------------------|
| **Retour** | `Optional<T>` | `T` (proxy) |
| **Requête SQL** | Immédiate (`SELECT`) | Différée (lazy — la requête n'est faite qu'à l'accès aux données) |
| **Si non trouvé** | `Optional.empty()` | Lève `EntityNotFoundException` à l'accès |
| **Usage recommandé** | Quand on veut vérifier l'existence | Quand on sait que l'entité existe (ex. : pour une association FK) |

```java
// findById — sûr, explicite
Optional<Student> opt = studentRepository.findById(1L);
Student student = opt.orElseThrow(() -> new ResourceNotFoundException("Student", 1L));

// getReferenceById — retourne un proxy, la requête SQL est lazy
Student proxy = studentRepository.getReferenceById(1L);
// La requête SQL ne se déclenche qu'ici :
String name = proxy.getName(); // → peut lancer EntityNotFoundException
```

> **Bonne pratique :** Préférer `findById()` dans les contrôleurs pour contrôler explicitement le cas "non trouvé".

---

### Q5. À quoi sert `@Valid` ?

`@Valid` (ou `@Validated`) déclenche la validation des contraintes Bean Validation (JSR-380) définies sur les champs de l'objet reçu.

Sans `@Valid`, Spring désérialise le JSON et passe l'objet à la méthode **sans vérifier** les contraintes (`@NotBlank`, `@Email`, `@Size`, etc.).

```java
@PostMapping
public ResponseEntity<StudentDTO> create(@Valid @RequestBody Student student) {
    // Spring valide `student` avant d'entrer dans cette méthode.
    // Si name est vide ou email invalide → HTTP 400 automatiquement
    return ResponseEntity.status(HttpStatus.CREATED).body(StudentDTO.from(...));
}
```

**Contraintes utilisées dans ce TP :**

```java
@NotBlank(message = "Name is required")
private String name;

@NotBlank(message = "Email is required")
@Email(message = "Email must be valid")
private String email;
```

Quand la validation échoue, Spring lève une `MethodArgumentNotValidException`, interceptée par notre `GlobalExceptionHandler` qui retourne un HTTP 400 avec la liste des erreurs par champ.

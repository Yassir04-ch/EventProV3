2. Authentication et Authorization
Authentication
    L'authentification permet de vérifier l'identité d'un utilisateur à partir de ses identifiants.

Authorization
    L'autorisation permet de vérifier si un utilisateur possède les droits nécessaires pour effectuer une action.

Différence entre 401 et 403
    401 : Authentification absente ou invalide, exemple : mot de passe incorrect
    403 : Accès interdit, exemple : client qui tente d'accéder à une ressource réservée à admin

2. Roles, Permissions et Authorities
    Role : représente le type d'utilisateur.
    Permission : représente une action autorisée.
    GrantedAuthority : représente une autorité reconnue par Spring Security

3. Principle of Least Privilege
   Le principe du moindre privilège consiste à attribuer à chaque utilisateur uniquement les droits nécessaires à ses responsabilités.

4. Principales attaques de sécurité
   Brute Force : Tentatives répétées de mots de passe pour accéder à un compte.
         Protection : validation et encodage des données, CSP et utilisation sécurisée du HTML.

   Cross-Site Scripting (XSS) : Injection de code JavaScript malveillant dans une application Web.
         Protection : validation et encodage des données, CSP et utilisation sécurisée du HTML.

   Cross-Site Request Forgery (CSRF) : Une attaque qui pousse un utilisateur authentifié à effectuer une action non souhaitée.
         Protection : tokens CSRF, configuration des cookies et vérification de l'origine.

   Session Fixation : L'attaquant tente d'imposer un identifiant de session connu à la victime.
         Protection : régénération de l'identifiant de session après authentification.

   Session Hijacking : Vol d'un identifiant de session pour prendre le contrôle d'une session utilisateur.
         Protection : HTTPS, cookies sécurisés, expiration des sessions et déconnexion.

   Broken Object Level Authorization (BOLA) : Accès non autorisé à une ressource appartenant à un autre utilisateur en manipulant son identifiant.
        Exemple EventPro : un CLIENT modifie l'ID d'une réservation pour consulter celle d'un autre CLIENT.
        Protection : vérification de la propriété de la ressource côté backend, notamment dans la couche Service.

6. HTTPS et TLS

    HTTPS sécurise les communications entre le client et le serveur grâce au protocole TLS.
    
    Les trois propriétés principales :
      Confidentialité : protection des données échangées.
      Intégrité : détection des modifications des données.
      Authenticité : vérification de l'identité du serveur.
    
    Base64 et chiffrement
       HTTP Basic Authentication utilise Base64 pour encoder les identifiants.
       Base64 n'est pas un mécanisme de chiffrement. HTTPS est donc indispensable pour protéger les identifiants pendant leur transmission.
    
    HSTS
       HTTP Strict Transport Security (HSTS) permet d'indiquer au navigateur qu'il doit utiliser HTTPS pour communiquer avec le serveur.

7. Sécurité des API REST
    * Pourquoi le frontend ne peut pas assurer seul la sécurité du backend ?
        - le frontend permet de controler les données saisies par utilisateur et de faciliter son utilisation de l'apptication. cependant il ne peut pas garantir la sécurité du backend.
        - En effet, le code frontend s'exécute dans le navigateur et peut être modifié ou contourné par l'utilisateur.
    * Les risques liés aux appels directs avec Postman et cURL
       - Postman et cURL permettent d'envoyer directement des requêtes HTTP vers une API REST, sans passer par le frontend.
       - Ces outils sont utiles pour tester les API, mais ils peuvent aussi être utilisés pour contourner les contrôles du frontend.
       - Pour éviter ces risques, le backend doit vérifier les données, l'authentification, les autorisations et les règles métier.
    * OWASP API Security Top 10
      - L'OWASP API Security Top 10 présente les dix principales catégories de risques de sécurité liés aux API.
       1 - Broken Object Level Authorization (BOLA)
       2 - Broken Authentication
       3 - Broken Object Property Level Authorization
       4- Unrestricted Resource Consumption
       5- Broken Function Level Authorization
       6- Unrestricted Access to Sensitive Business Flows
       7- Server Side Request Forgery (SSRF)
       8- Security Misconfiguration
       9- Improper Inventory Management
       10- Unsafe Consumption of APIs
    * Le principe de Defense in Depth
      - La Defense in Depth (défense en profondeur) est un principe de sécurité qui consiste à utiliser plusieurs couches de protection pour sécuriser une application.
      - L'objectif est de ne pas dépendre d'un seul mécanisme de sécurité. Si une couche échoue, les autres peuvent encore protéger l'application.


        

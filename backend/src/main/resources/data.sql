-- Initial data for SmartSupport
-- Only insert if tables are empty

-- Categories
INSERT IGNORE INTO categories (id, name, description, created_at)
VALUES
    (1, 'Technique', 'Problèmes techniques et bugs', NOW()),
    (2, 'Facturation', 'Questions de facturation et paiement', NOW()),
    (3, 'Compte', 'Gestion du compte utilisateur', NOW()),
    (4, 'Général', 'Questions générales', NOW()),
    (5, 'Performance', 'Problèmes de performance et lenteurs', NOW());

-- Admin user (password: Admin@123)
INSERT IGNORE INTO users (id, name, email, password, role, active, created_at)
VALUES (1, 'Admin SmartSupport', 'admin@smartsupport.com',
        '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKMiV.h0NHOL9.XSRY2rGIvERAzG',
        'ADMIN', true, NOW());

-- Agent user (password: Agent@123)
INSERT IGNORE INTO users (id, name, email, password, role, active, created_at)
VALUES (2, 'Agent Support', 'agent@smartsupport.com',
        '$2a$10$xIFt7rBtOOGaXn2dqKK3ZeYqZbNvPpPpMzJcKqWj0Q3AsCKHgCkHm',
        'AGENT', true, NOW());

-- Client user (password: Client@123)
INSERT IGNORE INTO users (id, name, email, password, role, active, created_at)
VALUES (3, 'Jean Dupont', 'client@example.com',
        '$2a$10$jRxsToFwuOGMuN5VYo7oIeVsN7rB8b8bGUwYNaVpKfcLHwqBODJCi',
        'CLIENT', true, NOW());

-- Knowledge Base entries
INSERT IGNORE INTO knowledge_base (id, title, content, category, tags, active, created_at, updated_at)
VALUES
    (1, 'Réinitialisation du mot de passe',
     'Pour réinitialiser votre mot de passe: 1) Cliquez sur "Mot de passe oublié" sur la page de connexion. 2) Entrez votre adresse email. 3) Consultez votre boîte mail et cliquez sur le lien reçu. 4) Choisissez un nouveau mot de passe sécurisé. Le lien expire après 24 heures.',
     'Compte', 'mot de passe,connexion,authentification', true, NOW(), NOW()),

    (2, 'Problèmes de connexion',
     'Si vous ne pouvez pas vous connecter: 1) Vérifiez que votre email et mot de passe sont corrects. 2) Assurez-vous que la touche Majuscules n''est pas activée. 3) Effacez le cache et les cookies de votre navigateur. 4) Essayez un autre navigateur. 5) Si le problème persiste, contactez le support.',
     'Compte', 'connexion,login,authentification', true, NOW(), NOW()),

    (3, 'Remboursement et annulation',
     'Notre politique de remboursement: Les demandes de remboursement doivent être effectuées dans les 30 jours suivant l''achat. Pour annuler un abonnement: allez dans Paramètres > Abonnement > Annuler. Le remboursement est traité sous 5-10 jours ouvrables.',
     'Facturation', 'remboursement,annulation,facturation', true, NOW(), NOW()),

    (4, 'Mise à jour des informations de facturation',
     'Pour mettre à jour vos informations de paiement: 1) Connectez-vous à votre compte. 2) Allez dans Paramètres > Facturation. 3) Cliquez sur "Modifier le mode de paiement". 4) Entrez vos nouvelles informations. 5) Sauvegardez les modifications.',
     'Facturation', 'facturation,paiement,carte de crédit', true, NOW(), NOW()),

    (5, 'Problèmes de performance et lenteurs',
     'Si l''application est lente: 1) Vérifiez votre connexion Internet. 2) Videz le cache du navigateur (Ctrl+Shift+Delete). 3) Fermez les onglets inutiles. 4) Désactivez les extensions du navigateur. 5) Essayez en navigation privée. Si le problème persiste, il peut s''agir d''une maintenance côté serveur.',
     'Performance', 'performance,lenteur,cache,navigateur', true, NOW(), NOW()),

    (6, 'Comment créer un ticket de support',
     'Pour créer un ticket: 1) Cliquez sur "Nouveau Ticket" dans le menu. 2) Choisissez la catégorie appropriée. 3) Sélectionnez la priorité (Faible, Moyenne, Haute, Urgente). 4) Décrivez votre problème en détail. 5) Ajoutez des captures d''écran si nécessaire. 6) Cliquez sur "Soumettre".',
     'Général', 'ticket,support,aide', true, NOW(), NOW()),

    (7, 'Délais de réponse du support',
     'Nos délais de réponse selon la priorité: Urgente: 1 heure, Haute: 4 heures, Moyenne: 24 heures, Faible: 72 heures. Les tickets sont traités du lundi au vendredi de 9h à 18h (CET). Pour les urgences hors horaires, consultez notre documentation en ligne.',
     'Général', 'délai,réponse,support,sla', true, NOW(), NOW()),

    (8, 'Erreur 404 - Page non trouvée',
     'L''erreur 404 signifie que la page demandée n''existe pas. Causes possibles: 1) L''URL est incorrecte (vérifiez l''orthographe). 2) La page a été déplacée ou supprimée. 3) Le lien est obsolète. Solution: Retournez à la page d''accueil et naviguez depuis là. Si vous avez cliqué un lien depuis notre site, contactez le support.',
     'Technique', 'erreur,404,page,bug', true, NOW(), NOW());

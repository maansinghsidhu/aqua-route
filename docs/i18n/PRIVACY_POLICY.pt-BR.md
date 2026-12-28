# Política de Privacidade — AquaRoute

**Data de vigência:** 28 de dezembro de 2026  
**Desenvolvedor:** Northfield Software LTD  
**Endereço:** 89 Queens Head Road, Birmingham, Reino Unido  
**E-mail de contato:** support@northfieldsoftware.co.uk  
**Telefone:** +447821354276  

## 1. Arquitetura 100% Offline
O AquaRoute foi projetado para funcionar 100% offline. Paradas de piscina, códigos de portão, leituras químicas, registros de dosagem e listas de verificação são armazenados localmente no seu dispositivo usando Android Room e DataStore. Você nunca é obrigado a criar uma conta ou fazer login para usar a calculadora LSI, listas de rota ou ferramentas de SMS.

## 2. Permissões Mínimas e Seletor de Fotos
O AquaRoute não solicita permissões de câmera, localização, contatos ou armazenamento amplo. Ao anexar fotos de antes e depois a um relatório ou analisar uma tira com o Diagnóstico IA, o AquaRoute utiliza o Seletor de Fotos do Sistema Android (sem permissões), garantindo que o aplicativo leia apenas a imagem selecionada especificamente.

## 3. Sincronização Cloud e Diagnóstico IA Opcionais (Pro)
- **Login opcional com Google e sincronização no Firestore:** Se você optar por entrar via Google Credential Manager nas Configurações, suas paradas, registros, modelos e preferências serão sincronizados em um banco de dados Cloud Firestore isolado (`aqua-route`) vinculado estritamente ao seu ID de usuário autenticado (`/users/{uid}/...`). Você pode sair a qualquer momento.
- **Diagnóstico IA de tiras e equipamentos:** Ao acionar um diagnóstico IA online, a imagem selecionada e o texto de sintomas são enviados via Firebase AI Logic (`gemini-2.5-flash`) exclusivamente para gerar leituras de água e etapas de remediação. Nenhum identificador de publicidade ou SDK de rastreamento comportamental está incluído.

## 4. Google Play Billing
Assinaturas e desbloqueios vitalícios no aplicativo (`aquaroute_pro_monthly`, `aquaroute_pro_yearly`, `aquaroute_pro_lifetime`) são processados com segurança pelo Google Play Billing. A Northfield Software LTD não coleta nem armazena detalhes de cartões de pagamento.

## 5. Exportação de Dados, Exclusão e Contato
Você pode exportar sua rota completa e registros químicos como CSV ou JSON a qualquer momento, ou excluir paradas individuais diretamente no aplicativo. Para solicitações de exclusão de dados ou dúvidas de privacidade, envie um e-mail para **support@northfieldsoftware.co.uk**.

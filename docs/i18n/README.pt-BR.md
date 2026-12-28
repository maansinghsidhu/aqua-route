# AquaRoute — Calculadora LSI e Console de Rotas para Piscinas

**AquaRoute** (`com.northfield.aquaroute`) é um console de campo Android 100% offline projetado para técnicos de piscinas e operadores de rotas autônomos. Calcule com exatidão o equilíbrio do Índice de Saturação de Langelier (LSI), determine dosagens químicas adaptadas à superfície e formato da piscina, gerencie paradas em áreas sem sinal e compartilhe resumos ou avisos impressos em PDF sem logins obrigatórios ou dependência de nuvem.

## Principais Recursos
- **Console de Medidor LSI Semicircular ao Vivo:** Arco de saturação de `-0,50` a `+0,50` que muda suavemente entre Corrosivo, Equilibrado e Incrustante ao ajustar pH, temperatura, dureza cálcica, alcalinidade total, CYA e TDS/Sal.
- **Motor de Dosagem Química Exata:** Calcula ajustes precisos em unidades imperiais ou métricas para cloro líquido (12,5%), ácido muriático (31,45%), bicarbonato de sódio, cloreto de cálcio e estabilizante CYA para piscinas de gesso, vinil ou fibra de vidro.
- **Carrossel Horizontal de Paradas de Rota:** Navegue pelas paradas do dia com códigos de portão, registros de PSI do filtro, listas de verificação de cestos, escovação e aspiração, e compartilhe resumos por SMS instantaneamente.
- **Widget de Tela Inicial Jetpack Glance e Ações Rápidas:** Visualize paradas pendentes e códigos de acesso direto na tela inicial ou conclua paradas direto na barra de notificações.
- **AquaRoute Pro (`Google Play Billing v8`):** Desbloqueia avisos em PDF personalizados com seletor de fotos antes/depois, diagnóstico de tiras e geradores de sal com IA Gemini 2.5 Flash, gráficos de tendências LSI de 12 meses, análise de custos e backup opcional no Cloud Firestore.

## Construção e Verificação
```bash
./gradlew spotlessCheck detekt lintDebug testDebugUnitTest
```

## Privacidade e Suporte
- **Desenvolvedor:** Northfield Software LTD (Birmingham, Reino Unido)
- **Suporte:** `support@northfieldsoftware.co.uk`
- **Política de Privacidade:** [PRIVACY_POLICY.pt-BR.md](PRIVACY_POLICY.pt-BR.md)

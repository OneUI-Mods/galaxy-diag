# Galaxy DIAG

[日本語](../README.md) · [English](../README.en.md) · [한국어](README.ko.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [Русский](README.ru.md) · [Português (Brasil)](README.pt-BR.md) · [Bahasa Indonesia](README.id.md) · [Türkçe](README.tr.md) · [Español](README.es.md)

Galaxy DIAG é um aplicativo root que prepara dispositivos Samsung Galaxy para medições de modem. Ao abri-lo, o app envia a permissão DIAG e verifica a conexão com o modem (MPSS); quando pronto, permite abrir o Network Signal Guru (NSG) com **Abrir NSG**.

## Requisitos

- Dispositivo Samsung Galaxy compatível com Android 17 (API 37) ou superior (`minSdk = 37`, `targetSdk = 37`)
- Ambiente root funcional, como KernelSU
- Network Signal Guru instalado separadamente para medições

Em dispositivos não compatíveis, o app exibe aviso de incompatibilidade; se não for possível ler a versão da One UI, toque em **Tentar novamente**. Atualizações do sistema ou do modem podem afetar a compatibilidade mesmo no mesmo modelo.

## Instalação e uso

1. Instale o APK assinado pelo [OneUI Mods Manager](https://github.com/OneUI-Mods/OneUIModsManager) ou [Releases](https://github.com/OneUI-Mods/galaxy-diag/releases).
2. **Conceda acesso root ao Galaxy DIAG** no KernelSU ou no seu gerenciador de root (se `su` estiver oculto, conceda antes de abrir pela primeira vez).
3. Abra o Galaxy DIAG; preparar a conexão pode levar mais de dez segundos.
4. Quando o cartão mostrar pronto para medição, toque em **Abrir NSG**.

Use **Verificar status** para conferir a conexão e **Reaplicar** caso apareça conexão parcial.

## Aplicação automática na inicialização e revogação

**Aplicar na inicialização** vem ativado por padrão, aplicando a permissão DIAG uma vez após cada boot ou atualização (com até duas novas tentativas em caso de falha). Se desativado, a preferência é preservada.

Selecione **Revogar permissão DIAG → Revogar** para desativar a aplicação automática e desconectar. **Mesmo com a aplicação automática desativada, abrir o Galaxy DIAG reaplica a permissão DIAG** — mantenha o app fechado até a próxima medição para continuar desconectado.

## Interface, aparência e idiomas suportados

Utiliza Material 3 com temas padrão do sistema, claro e escuro, suporte a **Material You** e visualização em tela cheia de **Licenças de código aberto** com busca e cópia.

### Idiomas suportados

O aplicativo oferece suporte completo aos 10 idiomas abaixo. No Android 13 e superior, você também pode definir o idioma individualmente em **Configurações → Aplicativos → Galaxy DIAG → Idioma**.

- Inglês (`en`)
- Japonês (`ja`)
- Coreano (`ko`)
- Chinês simplificado (`zh-CN`)
- Chinês tradicional (`zh-TW`)
- Russo (`ru`)
- Português (Brasil) (`pt-BR`)
- Indonésio (`id`)
- Turco (`tr`)
- Espanhol (`es`)

## Bateria, privacidade e tamanho do APK

Não executa serviço persistente, não faz monitoramento periódico e não realiza requisições de rede; o processo auxiliar root encerra-se logo após concluir a tarefa. O APK de lançamento utiliza R8, exclui metadados desnecessários, inclui apenas os 10 idiomas suportados e adota assinatura V2/V3.

## Licença e documentação

Galaxy DIAG é distribuído sob a [MIT License](../LICENSE). Relate problemas em [Issues](https://github.com/OneUI-Mods/galaxy-diag/issues). Este não é um aplicativo oficial da Samsung.

- [Guia de desenvolvimento (desenvolvimento, assinatura e validação)](DEVELOPMENT.md)
- [Análise de comportamento DIAG e comparação de firmware](qualcomm-diag-firmware-comparison.md)
- [Ambiente de compilação](build-environment.md)

[Catálogo de aplicativos OneUI Mods](https://github.com/OneUI-Mods)

## Apoie o desenvolvimento

Se este projeto é útil para você, considere apoiar meu trabalho pelo [GitHub Sponsors](https://github.com/sponsors/ryuya0124).

[![Apoie o desenvolvimento](https://img.shields.io/badge/Sponsor-EA4AAA?style=for-the-badge&logo=githubsponsors&logoColor=white)](https://github.com/sponsors/ryuya0124)

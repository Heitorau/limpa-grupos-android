# Limpa Grupos (lembretes)

Aplicativo Android que envia lembretes em intervalos escolhidos para você abrir o WhatsApp e limpar uma conversa manualmente.

> O app não lê mensagens nem executa a limpeza. O WhatsApp não oferece a aplicativos externos uma API pública para acionar "Limpar conversa".

## Baixar no celular

1. Abra a aba **Actions** deste repositório.
2. Entre na execução mais recente de **Build Android APK** concluída.
3. Na seção **Artifacts**, toque em `limpa-grupos-apk` para baixar o ZIP.
4. Extraia o ZIP e abra `app-debug.apk` no Android. Talvez seja necessário permitir a instalação pelo navegador/gerenciador de arquivos.

## Compilar

O GitHub Actions compila automaticamente em cada push. Para compilar localmente, use Android Studio com JDK 17 e Android SDK 35 e execute `gradle assembleDebug`.

## Uso

Escolha o intervalo, toque em **Ativar lembretes** e permita notificações. A notificação oferece um botão para abrir o WhatsApp; dentro dele, selecione a conversa e use o menu **Limpar conversa**.

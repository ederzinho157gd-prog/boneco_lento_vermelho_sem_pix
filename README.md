# Boneco Lento Pro — chaves de acesso

O app exige uma chave online. Cada chave tem prazo em dias contado desde a primeira ativação e fica vinculada ao primeiro aparelho que a usar. No painel é possível ver, criar e bloquear chaves.

## Painel

https://ederzinho157gd-prog.github.io/boneco_lento_vermelho_sem_pix/

## Configuração do Supabase

1. Crie um projeto Supabase e aplique `supabase/migrations/202612130001_license_keys.sql`.
2. Publique as Edge Functions `activate-license` e `manage-licenses` da pasta `supabase/functions`.
3. Crie sua conta de administrador em **Authentication → Users** e copie o ID. No SQL Editor, autorize essa conta:

   ```sql
   insert into public.license_admins (user_id)
   values ('COLE-O-ID-DA-SUA-CONTA');
   ```

4. No painel, informe a URL e a publishable key do projeto, entre com a conta de administrador e crie chaves definindo nome e dias.
5. Configure `app/src/main/assets/www/assets/license-config.js` com a URL e publishable key. Depois execute o workflow **Build and publish APK** para publicar o APK atualizado.

A service role key nunca deve ser colocada no app ou no site. O painel usa login de administrador; as funções de servidor fazem a emissão, ativação única e revogação.

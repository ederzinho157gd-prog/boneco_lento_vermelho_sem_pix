import { createClient } from 'npm:@supabase/supabase-js@2'

const corsHeaders = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Headers': 'authorization, x-client-info, apikey, content-type',
  'Access-Control-Allow-Methods': 'POST, OPTIONS',
}

const json = (body: unknown, status = 200) => new Response(JSON.stringify(body), {
  status,
  headers: { ...corsHeaders, 'Content-Type': 'application/json' },
})

const sha256 = async (value: string) => {
  const digest = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(value))
  return Array.from(new Uint8Array(digest), (byte) => byte.toString(16).padStart(2, '0')).join('')
}

const newKey = () => {
  const bytes = crypto.getRandomValues(new Uint8Array(20))
  const hex = Array.from(bytes, (byte) => byte.toString(16).padStart(2, '0')).join('').toUpperCase()
  return `BLP-${hex.match(/.{1,5}/g)!.join('-')}`
}

Deno.serve(async (request) => {
  if (request.method === 'OPTIONS') return new Response('ok', { headers: corsHeaders })
  if (request.method !== 'POST') return json({ error: 'method_not_allowed' }, 405)

  try {
    const supabaseUrl = Deno.env.get('SUPABASE_URL')!
    const publishableKey = Deno.env.get('SUPABASE_ANON_KEY')!
    const serviceRoleKey = Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!
    const authorization = request.headers.get('Authorization')
    if (!authorization) return json({ error: 'unauthorized' }, 401)

    const userClient = createClient(supabaseUrl, publishableKey, {
      global: { headers: { Authorization: authorization } },
      auth: { persistSession: false },
    })
    const { data: userData, error: userError } = await userClient.auth.getUser()
    if (userError || !userData.user) return json({ error: 'unauthorized' }, 401)

    const adminClient = createClient(supabaseUrl, serviceRoleKey, { auth: { persistSession: false } })
    const { data: admin, error: adminError } = await adminClient
      .from('license_admins').select('user_id').eq('user_id', userData.user.id).maybeSingle()
    if (adminError || !admin) return json({ error: 'admin_only' }, 403)

    const body = await request.json()
    if (body.action === 'list') {
      const { data, error } = await adminClient.from('licenses')
        .select('id,customer_name,duration_days,created_at,activated_at,expires_at,revoked_at')
        .order('created_at', { ascending: false }).limit(200)
      if (error) throw error
      return json({ licenses: data })
    }

    if (body.action === 'create') {
      const days = Number(body.days)
      const customerName = typeof body.customerName === 'string' ? body.customerName.trim().slice(0, 100) : ''
      if (!Number.isInteger(days) || days < 1 || days > 3650) return json({ error: 'days_must_be_1_to_3650' }, 400)
      const key = newKey()
      const { error } = await adminClient.from('licenses').insert({
        key_hash: await sha256(key),
        customer_name: customerName,
        duration_days: days,
      })
      if (error) throw error
      return json({ key, customerName, days })
    }

    if (body.action === 'revoke') {
      if (typeof body.id !== 'string') return json({ error: 'invalid_license_id' }, 400)
      const { error } = await adminClient.from('licenses').update({ revoked_at: new Date().toISOString() })
        .eq('id', body.id).is('revoked_at', null)
      if (error) throw error
      return json({ revoked: true })
    }

    return json({ error: 'unknown_action' }, 400)
  } catch (error) {
    console.error('manage-licenses failed:', error)
    return json({ error: 'service_unavailable' }, 500)
  }
})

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

Deno.serve(async (request) => {
  if (request.method === 'OPTIONS') return new Response('ok', { headers: corsHeaders })
  if (request.method !== 'POST') return json({ error: 'method_not_allowed' }, 405)

  try {
    const { key, deviceId } = await request.json()
    if (typeof key !== 'string' || key.trim().length < 12 || key.length > 100 ||
        typeof deviceId !== 'string' || deviceId.length < 16 || deviceId.length > 200) {
      return json({ valid: false, reason: 'invalid_request' }, 400)
    }

    const supabase = createClient(Deno.env.get('SUPABASE_URL')!, Deno.env.get('SUPABASE_SERVICE_ROLE_KEY')!)
    const keyHash = await sha256(key.trim().toUpperCase())
    const deviceHash = await sha256(deviceId)
    const { data, error } = await supabase.rpc('activate_license', {
      p_key_hash: keyHash,
      p_device_hash: deviceHash,
    }).single()

    if (error) throw error
    return json(data)
  } catch (error) {
    console.error('activate-license failed:', error)
    return json({ valid: false, reason: 'service_unavailable' }, 500)
  }
})

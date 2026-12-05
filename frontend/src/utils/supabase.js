import { createClient } from '@supabase/supabase-js'

const supabaseUrl = 'https://wehxmzyefmyagwszfled.supabase.co'
const supabaseKey = 'sb_publishable_7K1OCs-7dU8a77-Et8x87w_h6U9Kwng'

//laInkF4e3ExwjOyo
export const supabase = createClient(supabaseUrl, supabaseKey)
import { createPinia } from 'pinia'
import Vant from 'vant'
import { createApp } from 'vue'

import 'vant/lib/index.css'
import './styles/index.scss'

import { setUnauthorizedHandler } from './api/request'
import App from './App.vue'
import router from './router'
import { useAuthStore } from './stores/auth'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(Vant)

setUnauthorizedHandler(() => {
  const authStore = useAuthStore()
  authStore.reset()

  const current = router.currentRoute.value
  if (!current.meta.public) {
    router.replace({
      path: '/login',
      query: { redirect: current.fullPath },
    })
  }
})

app.mount('#app')
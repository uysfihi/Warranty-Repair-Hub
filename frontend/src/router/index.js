import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {
            path: '/',
            redirect: '/login'
        },
        {
            path: '/login',
            name: 'Login',
            component: () => import('../views/Login.vue')
        },
        {
            path: '/',
            component: () => import('../views/Layout.vue'),
            redirect: '/dashboard',
            children: [
                {
                    path: 'dashboard',
                    name: 'Dashboard',
                    component: () => import('../views/Dashboard.vue')
                },
                {
                    path: 'products',
                    name: 'Products',
                    component: () => import('../views/ProductList.vue')
                },
                {
                    path: 'repair-requests',
                    name: 'repair-requests',
                    component: () => import('../views/RepairList.vue')
                }
            ]
        }
    ],
});

// Global route guard to protect authenticated routes
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')

    if (to.path === '/login') {
        // Redirect to dashboard if already logged in
        if (token) {
            next('/dashboard')
        } else {
            next()
        }
    } else {
        // Redirect to login if attempting to access protected routes without a token
        if (!token) {
            next('/login')
        } else {
            next()
        }
    }
})

export default router;
import {createRouter, createWebHistory} from 'vue-router'
import store from '../store'
import LoginPage from '../views/LoginPage.vue'
import HomePage from '../views/HomePage.vue'
import ProfilePage from '../views/ProfilePage.vue'
import MyRequestsPage from '../views/MyRequestsPage.vue'
import MyServicesPage from '../views/MyServicesPage.vue'
import AllRequestsPage from '../views/AllRequestsPage.vue'
import AllServicesPage from '../views/AllServicesPage.vue'
import StatisticsSummaryPage from '../views/StatisticsSummaryPage.vue'
import StatisticsDetailsPage from '../views/StatisticsDetailsPage.vue'

const routes = [
    {path: '/', redirect: '/login'},
    {path: '/login', component: LoginPage},
    {path: '/home', component: HomePage},
    {path: '/profile', component: ProfilePage},
    {path: '/my-requests', component: MyRequestsPage},
    {path: '/my-services', component: MyServicesPage},
    {path: '/all-requests', component: AllRequestsPage},
    {path: '/all-services', component: AllServicesPage},
    {path: '/statistics-summary', component: StatisticsSummaryPage},
    {path: '/statistics-details', component: StatisticsDetailsPage}
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to, from, next) => {
    const isLoggedIn = store.getters.isLoggedIn
    if (to.path !== '/login' && to.path !== '/register' && !isLoggedIn) {
        next('/login')
    } else {
        next()
    }
})

export default router
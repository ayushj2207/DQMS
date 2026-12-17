package controller;

import dao.UserDao;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class StartupListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            new UserDao().seedDemoAccounts();
        } catch (Exception ex) {
            e.getServletContext().log("Could not create demo accounts. Is MySQL running?", ex);
        }
    }
}

package com.demo.testng;

import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.servlet.LoginServlet;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.mockito.Mockito.*;

/**
 * TestNG + Mockito tests for LoginServlet covering BR-AUTH-04.
 */
public class TC05_LoginServletTest {

    private AuthService authService;
    private LoginServlet servlet;
    private HttpServletRequest request;
    private HttpServletResponse response;
    private HttpSession session;
    private RequestDispatcher dispatcher;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        // Initialize fresh mocks before each TestNG method
        authService = mock(AuthService.class);
        servlet = new LoginServlet(authService);
        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getContextPath()).thenReturn("");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01: doGet without session forwards to login.jsp")
    public void shouldForwardToLoginPageWhenNotAuthenticated() throws ServletException, IOException {
        // Arrange: no active session
        when(request.getSession(false)).thenReturn(null);
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doGet(request, response);

        // Assert: BR-AUTH-04 forwards to login.jsp
        verify(dispatcher).forward(request, response);
        verify(response, never()).sendRedirect(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_02: doGet with active session redirects to /packages")
    public void shouldRedirectToPackagesWhenAlreadyAuthenticated() throws ServletException, IOException {
        // Arrange: session already holds currentUser
        when(request.getSession(false)).thenReturn(session);
        when(session.getAttribute("currentUser")).thenReturn(new User(1, "admin", "a@b.c", "x", "ADMIN", true));

        // Act
        servlet.doGet(request, response);

        // Assert: authenticated user is redirected to /packages
        verify(response).sendRedirect("/packages");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_03: doPost valid credentials creates session and redirects")
    public void shouldCreateSessionAndRedirectOnValidLogin() throws ServletException, IOException {
        // Arrange: valid user returned by AuthService
        User admin = new User(1, "admin", "admin@petspa.vn", "Admin123", "ADMIN", true);
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Admin123");
        when(authService.login("admin", "Admin123")).thenReturn(admin);
        when(request.getSession(true)).thenReturn(session);

        // Act
        servlet.doPost(request, response);

        // Assert: session stores currentUser and redirects to /packages
        verify(session).setAttribute("currentUser", admin);
        verify(response).sendRedirect("/packages");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04: doPost invalid credentials sets error and forwards to login.jsp")
    public void shouldForwardWithErrorOnInvalidCredentials() throws ServletException, IOException {
        // Arrange: AuthService returns null for wrong password
        when(request.getParameter("username")).thenReturn("admin");
        when(request.getParameter("password")).thenReturn("Wrong123");
        when(authService.login("admin", "Wrong123")).thenReturn(null);
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doPost(request, response);

        // Assert: error attribute is set and login.jsp is rendered
        verify(request).setAttribute(eq("error"), anyString());
        verify(dispatcher).forward(request, response);
    }

    @Test(groups = {"regression"}, description = "TC_NG_05: doPost locked account sets error and forwards to login.jsp")
    public void shouldForwardWithLockedMessageWhenAccountLocked() throws ServletException, IOException {
        // Arrange: AuthService throws IllegalStateException for locked account
        when(request.getParameter("username")).thenReturn("locked");
        when(request.getParameter("password")).thenReturn("Locked123");
        when(authService.login("locked", "Locked123"))
                .thenThrow(new IllegalStateException("Tài khoản đã bị khóa"));
        when(request.getRequestDispatcher("/WEB-INF/views/login.jsp")).thenReturn(dispatcher);

        // Act
        servlet.doPost(request, response);

        // Assert: locked message is forwarded to login.jsp
        verify(request).setAttribute("error", "Tài khoản đã bị khóa");
        verify(dispatcher).forward(request, response);
    }
}

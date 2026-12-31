import { bookFormPage } from './features/admin/bookFormPage.js';
import { booksAdminPage } from './features/admin/booksAdminPage.js';
import { loansAdminPage } from './features/admin/loansAdminPage.js';
import { membersPage } from './features/admin/membersPage.js';
import { overviewPage } from './features/admin/overviewPage.js';
import { queriesPage } from './features/admin/queriesPage.js';
import { loginPage } from './features/auth/loginPage.js';
import { registerPage } from './features/auth/registerPage.js';
import { cataloguePage } from './features/catalogue/cataloguePage.js';
import { contactPage } from './features/contact/contactPage.js';
import { myBooksPage } from './features/loans/myBooksPage.js';
import { profilePage } from './features/profile/profilePage.js';

/** Each page returns the element to show. `nav` puts it in the sidebar of its role. */
export const routes = {
  '/login': { role: null, page: loginPage },
  '/register': { role: null, page: registerPage },
  '/catalogue': { role: 'USER', nav: 'Catalogue', icon: 'catalogue', page: cataloguePage },
  '/my-books': { role: 'USER', nav: 'My books', icon: 'loans', page: myBooksPage },
  '/contact': { role: 'USER', nav: 'Contact', icon: 'message', page: contactPage },
  '/profile': { role: 'USER', nav: 'Profile', icon: 'profile', page: profilePage },
  '/admin': { role: 'ADMIN', nav: 'Overview', icon: 'overview', page: overviewPage },
  '/admin/books': { role: 'ADMIN', nav: 'Books', icon: 'catalogue', page: booksAdminPage },
  '/admin/book': { role: 'ADMIN', page: bookFormPage },
  '/admin/loans': { role: 'ADMIN', nav: 'Loans and fines', icon: 'loans', page: loansAdminPage },
  '/admin/members': { role: 'ADMIN', nav: 'Members', icon: 'members', page: membersPage },
  '/admin/queries': { role: 'ADMIN', nav: 'Queries', icon: 'message', page: queriesPage },
  '/admin/profile': { role: 'ADMIN', nav: 'Profile', icon: 'profile', page: profilePage },
};

export const homeOf = (user) => (!user ? '/login' : user.role === 'ADMIN' ? '/admin' : '/catalogue');

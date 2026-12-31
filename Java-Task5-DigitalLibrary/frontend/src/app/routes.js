import { bookFormPage } from './features/admin/bookFormPage.js';
import { booksAdminPage } from './features/admin/booksAdminPage.js';
import { loansAdminPage } from './features/admin/loansAdminPage.js';
import { membersPage } from './features/admin/membersPage.js';
import { queriesPage } from './features/admin/queriesPage.js';
import { loginPage } from './features/auth/loginPage.js';
import { registerPage } from './features/auth/registerPage.js';
import { cataloguePage } from './features/catalogue/cataloguePage.js';
import { contactPage } from './features/contact/contactPage.js';
import { myBooksPage } from './features/loans/myBooksPage.js';

/** Each page returns the element to show. `nav` puts it in the menu of its role. */
export const routes = {
  '/login': { role: null, page: loginPage },
  '/register': { role: null, page: registerPage },
  '/catalogue': { role: 'USER', nav: 'Catalogue', page: cataloguePage },
  '/my-books': { role: 'USER', nav: 'My books', page: myBooksPage },
  '/contact': { role: 'USER', nav: 'Contact', page: contactPage },
  '/admin/books': { role: 'ADMIN', nav: 'Books', page: booksAdminPage },
  '/admin/book': { role: 'ADMIN', page: bookFormPage },
  '/admin/loans': { role: 'ADMIN', nav: 'Loans and fines', page: loansAdminPage },
  '/admin/members': { role: 'ADMIN', nav: 'Members', page: membersPage },
  '/admin/queries': { role: 'ADMIN', nav: 'Queries', page: queriesPage },
};

export const homeOf = (user) => (!user ? '/login' : user.role === 'ADMIN' ? '/admin/books' : '/catalogue');

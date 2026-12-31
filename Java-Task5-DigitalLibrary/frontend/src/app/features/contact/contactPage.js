import { h, toast } from '../../shared/dom.js';
import { field, form } from '../../shared/forms.js';
import { post } from '../../shared/http.js';

export const contactPage = () =>
  h('section', { class: 'narrow' },
    h('h1', null, 'Ask the library'),
    form('Send message', [
      field('Subject', { name: 'subject', maxlength: 120, required: true }),
      field('Message', { name: 'message', rows: 6, maxlength: 2000, required: true }, 'textarea'),
    ], async (values, element) => {
      await post('/queries', values);
      element.reset();
      toast('Message sent. A librarian will read it.');
    }));

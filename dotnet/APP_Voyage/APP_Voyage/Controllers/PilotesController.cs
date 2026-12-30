using APP_Voyage.Models;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Mvc.Rendering;
using Microsoft.EntityFrameworkCore;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Threading.Tasks;

namespace APP_Voyage.Controllers
{
    [Authorize(Roles = "Admin")]
    public class PilotesController : Controller
    {
        private readonly BdAeroportContext _context;

        public PilotesController(BdAeroportContext context)
        {
            _context = context;
        }

        // GET: Pilotes
        public async Task<IActionResult> Index()
        {
            return View(await _context.Pilotes.ToListAsync());
        }

        // GET: Pilotes/Details/5
        public async Task<IActionResult> Details(int? id)
        {
            if (id == null)
            {
                return NotFound();
            }

            var pilote = await _context.Pilotes
                .FirstOrDefaultAsync(m => m.NumPil == id);
            if (pilote == null)
            {
                return NotFound();
            }

            return View(pilote);
        }

        // GET: Pilotes/Create
        public IActionResult Create()
        {
            return View();
        }

        // POST: Pilotes/Create
        // To protect from overposting attacks, enable the specific properties you want to bind to.
        // For more details, see http://go.microsoft.com/fwlink/?LinkId=317598.
        [HttpPost]
        [ValidateAntiForgeryToken]
        public async Task<IActionResult> Create([Bind("NumPil,NomPil,PrenomPil,VilleDomicile,NumTel,Email,Salaire")] Pilote pilote)
        {
            if (ModelState.IsValid)
            {
                _context.Add(pilote);
                await _context.SaveChangesAsync();
                return RedirectToAction(nameof(Index));
            }
            return View(pilote);
        }

        // GET: Pilotes/Edit/5
        public async Task<IActionResult> Edit(int? id)
        {
            if (id == null)
            {
                return NotFound();
            }

            var pilote = await _context.Pilotes.FindAsync(id);
            if (pilote == null)
            {
                return NotFound();
            }
            return View(pilote);
        }

        // POST: Pilotes/Edit/5
        // To protect from overposting attacks, enable the specific properties you want to bind to.
        // For more details, see http://go.microsoft.com/fwlink/?LinkId=317598.
        [HttpPost]
        [ValidateAntiForgeryToken]
        public async Task<IActionResult> Edit(int id, [Bind("NumPil,NomPil,PrenomPil,VilleDomicile,NumTel,Email,Salaire")] Pilote pilote)
        {
            if (id != pilote.NumPil)
            {
                return NotFound();
            }

            if (ModelState.IsValid)
            {
                try
                {
                    _context.Update(pilote);
                    await _context.SaveChangesAsync();
                }
                catch (DbUpdateConcurrencyException)
                {
                    if (!PiloteExists(pilote.NumPil))
                    {
                        return NotFound();
                    }
                    else
                    {
                        throw;
                    }
                }
                return RedirectToAction(nameof(Index));
            }
            return View(pilote);
        }

        // GET: Pilotes/Delete/5
        public async Task<IActionResult> Delete(int? id)
        {
            if (id == null)
            {
                return NotFound();
            }

            var pilote = await _context.Pilotes
                .FirstOrDefaultAsync(m => m.NumPil == id);
            if (pilote == null)
            {
                return NotFound();
            }

            return View(pilote);
        }

        // POST: Pilotes/Delete/5
        [HttpPost, ActionName("Delete")]
        [ValidateAntiForgeryToken]
        public async Task<IActionResult> DeleteConfirmed(int id)
        {
            var pilote = await _context.Pilotes.FindAsync(id);
            if (pilote != null)
            {
                _context.Pilotes.Remove(pilote);
            }

            await _context.SaveChangesAsync();
            return RedirectToAction(nameof(Index));
        }

        private bool PiloteExists(int id)
        {
            return _context.Pilotes.Any(e => e.NumPil == id);
        }
    }
}

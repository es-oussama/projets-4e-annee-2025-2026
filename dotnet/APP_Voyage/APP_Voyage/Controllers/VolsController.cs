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
    [Authorize(Roles = "Admin,User")]
    public class VolsController : Controller
    {
        private readonly BdAeroportContext _context;

        public VolsController(BdAeroportContext context)
        {
            _context = context;
        }

        // GET: Vols
        public async Task<IActionResult> Index()
        {
            var bdAeroportContext = _context.Vols.Include(v => v.NumAvNavigation).Include(v => v.NumPilNavigation);
            return View(await bdAeroportContext.ToListAsync());
        }

        // GET: Vols/Details/5
        public async Task<IActionResult> Details(int? id)
        {
            if (id == null)
            {
                return NotFound();
            }

            var vol = await _context.Vols
                .Include(v => v.NumAvNavigation)
                .Include(v => v.NumPilNavigation)
                .FirstOrDefaultAsync(m => m.NumVol == id);
            if (vol == null)
            {
                return NotFound();
            }

            return View(vol);
        }

        // GET: Vols/Create
        public IActionResult Create()
        {
            ViewData["NumAv"] = new SelectList(_context.Avions, "NumAv", "NumAv");
            ViewData["NumPil"] = new SelectList(_context.Pilotes, "NumPil", "NumPil");
            return View();
        }

        // POST: Vols/Create
        // To protect from overposting attacks, enable the specific properties you want to bind to.
        // For more details, see http://go.microsoft.com/fwlink/?LinkId=317598.
        [HttpPost]
        [ValidateAntiForgeryToken]
        public async Task<IActionResult> Create([Bind("NumVol,NumPil,NumAv,VilleDepart,VilleArrivee,DateDepart,DateArrivee")] Vol vol)
        {
            if (ModelState.IsValid)
            {
                _context.Add(vol);
                await _context.SaveChangesAsync();
                return RedirectToAction(nameof(Index));
            }
            ViewData["NumAv"] = new SelectList(_context.Avions, "NumAv", "NumAv", vol.NumAv);
            ViewData["NumPil"] = new SelectList(_context.Pilotes, "NumPil", "NumPil", vol.NumPil);
            return View(vol);
        }

        // GET: Vols/Edit/5
        public async Task<IActionResult> Edit(int? id)
        {
            if (id == null)
            {
                return NotFound();
            }

            var vol = await _context.Vols.FindAsync(id);
            if (vol == null)
            {
                return NotFound();
            }
            ViewData["NumAv"] = new SelectList(_context.Avions, "NumAv", "NumAv", vol.NumAv);
            ViewData["NumPil"] = new SelectList(_context.Pilotes, "NumPil", "NumPil", vol.NumPil);
            return View(vol);
        }

        // POST: Vols/Edit/5
        // To protect from overposting attacks, enable the specific properties you want to bind to.
        // For more details, see http://go.microsoft.com/fwlink/?LinkId=317598.
        [HttpPost]
        [ValidateAntiForgeryToken]
        public async Task<IActionResult> Edit(int id, [Bind("NumVol,NumPil,NumAv,VilleDepart,VilleArrivee,DateDepart,DateArrivee")] Vol vol)
        {
            if (id != vol.NumVol)
            {
                return NotFound();
            }

            if (ModelState.IsValid)
            {
                try
                {
                    _context.Update(vol);
                    await _context.SaveChangesAsync();
                }
                catch (DbUpdateConcurrencyException)
                {
                    if (!VolExists(vol.NumVol))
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
            ViewData["NumAv"] = new SelectList(_context.Avions, "NumAv", "NumAv", vol.NumAv);
            ViewData["NumPil"] = new SelectList(_context.Pilotes, "NumPil", "NumPil", vol.NumPil);
            return View(vol);
        }

        // GET: Vols/Delete/5
        public async Task<IActionResult> Delete(int? id)
        {
            if (id == null)
            {
                return NotFound();
            }

            var vol = await _context.Vols
                .Include(v => v.NumAvNavigation)
                .Include(v => v.NumPilNavigation)
                .FirstOrDefaultAsync(m => m.NumVol == id);
            if (vol == null)
            {
                return NotFound();
            }

            return View(vol);
        }

        // POST: Vols/Delete/5
        [HttpPost, ActionName("Delete")]
        [ValidateAntiForgeryToken]
        public async Task<IActionResult> DeleteConfirmed(int id)
        {
            var vol = await _context.Vols.FindAsync(id);
            if (vol != null)
            {
                _context.Vols.Remove(vol);
            }

            await _context.SaveChangesAsync();
            return RedirectToAction(nameof(Index));
        }

        private bool VolExists(int id)
        {
            return _context.Vols.Any(e => e.NumVol == id);
        }
    }
}

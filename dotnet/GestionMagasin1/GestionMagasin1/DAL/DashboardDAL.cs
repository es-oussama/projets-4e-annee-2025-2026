using System;
using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class DashboardDAL
    {
        private readonly string cs = ConfigurationManager.ConnectionStrings["GestionMagasinDB"].ConnectionString;

        public decimal GetTotalVentes30J()
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand(@"
                    SELECT ISNULL(SUM(Total),0)
                    FROM Ventes
                    WHERE DateVente >= DATEADD(DAY,-30, GETDATE())", cn);
                return Convert.ToDecimal(cmd.ExecuteScalar());
            }
        }

        public decimal GetTotalAchats30J()
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                // total calculé à partir des lignes achats
                var cmd = new SqlCommand(@"
                    SELECT ISNULL(SUM(la.Quantite * la.PrixAchat),0)
                    FROM Achats a
                    LEFT JOIN LigneAchats la ON la.IdAchat = a.IdAchat
                    WHERE a.DateAchat >= DATEADD(DAY,-30, GETDATE())", cn);
                return Convert.ToDecimal(cmd.ExecuteScalar());
            }
        }

        public int GetStockFaibleCount()
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand("SELECT COUNT(*) FROM Produits WHERE QuantiteStock <= SeuilAlerte", cn);
                return (int)cmd.ExecuteScalar();
            }
        }

        public int GetNbFournisseurs()
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand("SELECT COUNT(*) FROM Fournisseurs", cn);
                return (int)cmd.ExecuteScalar();
            }
        }

        public List<DashboardVenteItem> GetDernieresVentes(int top = 8)
        {
            var list = new List<DashboardVenteItem>();
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand($@"
                    SELECT TOP ({top}) IdVente, DateVente, Total
                    FROM Ventes
                    ORDER BY DateVente DESC", cn);

                var dr = cmd.ExecuteReader();
                while (dr.Read())
                {
                    list.Add(new DashboardVenteItem
                    {
                        IdVente = (int)dr["IdVente"],
                        DateVente = (DateTime)dr["DateVente"],
                        Total = (decimal)dr["Total"]
                    });
                }
            }
            return list;
        }

        public List<DashboardAchatItem> GetDerniersAchats(int top = 8)
        {
            var list = new List<DashboardAchatItem>();
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand($@"
                    SELECT TOP ({top}) a.IdAchat, a.DateAchat,
                           ISNULL(SUM(la.Quantite * la.PrixAchat),0) AS Total
                    FROM Achats a
                    LEFT JOIN LigneAchats la ON la.IdAchat = a.IdAchat
                    GROUP BY a.IdAchat, a.DateAchat
                    ORDER BY a.DateAchat DESC", cn);

                var dr = cmd.ExecuteReader();
                while (dr.Read())
                {
                    list.Add(new DashboardAchatItem
                    {
                        IdAchat = (int)dr["IdAchat"],
                        DateAchat = (DateTime)dr["DateAchat"],
                        Total = Convert.ToDecimal(dr["Total"])
                    });
                }
            }
            return list;
        }

        // returns 7 labels + series ventes/achats (day totals)
        public void GetSeries7J(out List<string> labels, out List<decimal> ventes, out List<decimal> achats)
        {
            labels = new List<string>();
            ventes = new List<decimal>();
            achats = new List<decimal>();

            // init days list: oldest -> newest
            for (int i = 6; i >= 0; i--)
            {
                var d = DateTime.Today.AddDays(-i);
                labels.Add(d.ToString("dd/MM"));
                ventes.Add(0);
                achats.Add(0);
            }

            using (var cn = new SqlConnection(cs))
            {
                cn.Open();

                // Ventes per day
                var cmdV = new SqlCommand(@"
                    SELECT CAST(DateVente AS date) AS D, ISNULL(SUM(Total),0) AS T
                    FROM Ventes
                    WHERE DateVente >= DATEADD(DAY,-6, CAST(GETDATE() AS date))
                    GROUP BY CAST(DateVente AS date)", cn);

                var dv = new Dictionary<string, decimal>();
                var drV = cmdV.ExecuteReader();
                while (drV.Read())
                {
                    var d = Convert.ToDateTime(drV["D"]).ToString("dd/MM");
                    dv[d] = Convert.ToDecimal(drV["T"]);
                }
                drV.Close();

                // Achats per day
                var cmdA = new SqlCommand(@"
                    SELECT CAST(a.DateAchat AS date) AS D,
                           ISNULL(SUM(la.Quantite * la.PrixAchat),0) AS T
                    FROM Achats a
                    LEFT JOIN LigneAchats la ON la.IdAchat = a.IdAchat
                    WHERE a.DateAchat >= DATEADD(DAY,-6, CAST(GETDATE() AS date))
                    GROUP BY CAST(a.DateAchat AS date)", cn);

                var da = new Dictionary<string, decimal>();
                var drA = cmdA.ExecuteReader();
                while (drA.Read())
                {
                    var d = Convert.ToDateTime(drA["D"]).ToString("dd/MM");
                    da[d] = Convert.ToDecimal(drA["T"]);
                }
                drA.Close();

                for (int i = 0; i < labels.Count; i++)
                {
                    var key = labels[i];
                    if (dv.ContainsKey(key)) ventes[i] = dv[key];
                    if (da.ContainsKey(key)) achats[i] = da[key];
                }
            }
        }
    }
}

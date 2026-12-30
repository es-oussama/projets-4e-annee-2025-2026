using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class VenteDAL
    {
        private readonly string cs = ConfigurationManager
            .ConnectionStrings["GestionMagasinDB"].ConnectionString;

        public int CreateVente(decimal total)
        {
            int idVente;

            using (SqlConnection cn = new SqlConnection(cs))
            {
                string sql = @"INSERT INTO Ventes (DateVente, Total)
                               OUTPUT INSERTED.IdVente
                               VALUES (GETDATE(), @Total)";

                SqlCommand cmd = new SqlCommand(sql, cn);
                cmd.Parameters.AddWithValue("@Total", total);

                cn.Open();
                idVente = (int)cmd.ExecuteScalar();
            }
            return idVente;
        }

        public void AddLigneVente(int idVente, LigneVente ligne)
        {
            using (SqlConnection cn = new SqlConnection(cs))
            {
                string sql = @"INSERT INTO LigneVentes
                               (IdVente, IdProduit, Quantite, PrixUnitaire)
                               VALUES (@Vente, @Produit, @Qte, @Prix)";

                SqlCommand cmd = new SqlCommand(sql, cn);
                cmd.Parameters.AddWithValue("@Vente", idVente);
                cmd.Parameters.AddWithValue("@Produit", ligne.IdProduit);
                cmd.Parameters.AddWithValue("@Qte", ligne.Quantite);
                cmd.Parameters.AddWithValue("@Prix", ligne.PrixUnitaire);

                cn.Open();
                cmd.ExecuteNonQuery();
            }
        }

        // ✅ Needed for returns: read sale lines
        public List<LigneVente> GetLignesVente(int idVente)
        {
            List<LigneVente> lignes = new List<LigneVente>();

            using (SqlConnection cn = new SqlConnection(cs))
            {
                string sql = @"SELECT IdProduit, Quantite, PrixUnitaire
                               FROM LigneVentes
                               WHERE IdVente = @IdVente";

                SqlCommand cmd = new SqlCommand(sql, cn);
                cmd.Parameters.AddWithValue("@IdVente", idVente);

                cn.Open();
                SqlDataReader dr = cmd.ExecuteReader();

                while (dr.Read())
                {
                    lignes.Add(new LigneVente
                    {
                        IdProduit = (int)dr["IdProduit"],
                        Quantite = (int)dr["Quantite"],
                        PrixUnitaire = (decimal)dr["PrixUnitaire"]
                    });
                }
            }

            return lignes;
        }
    }
}

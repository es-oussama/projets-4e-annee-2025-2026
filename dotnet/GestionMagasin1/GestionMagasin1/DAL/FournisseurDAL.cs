using System.Collections.Generic;
using System.Configuration;
using System.Data.SqlClient;
using GestionMagasin1.Models;

namespace GestionMagasin1.DAL
{
    public class FournisseurDAL
    {
        private readonly string cs = ConfigurationManager.ConnectionStrings["GestionMagasinDB"].ConnectionString;

        public List<Fournisseur> GetAll()
        {
            var list = new List<Fournisseur>();
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand("SELECT * FROM Fournisseurs", cn);
                var dr = cmd.ExecuteReader();
                while (dr.Read())
                {
                    list.Add(new Fournisseur
                    {
                        IdFournisseur = (int)dr["IdFournisseur"],
                        Nom = dr["Nom"].ToString(),
                        Telephone = dr["Telephone"].ToString(),
                        Email = dr["Email"].ToString()
                    });
                }
            }
            return list;
        }

        public Fournisseur GetById(int id)
        {
            Fournisseur f = null;
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand("SELECT * FROM Fournisseurs WHERE IdFournisseur=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", id);
                var dr = cmd.ExecuteReader();
                if (dr.Read())
                {
                    f = new Fournisseur
                    {
                        IdFournisseur = (int)dr["IdFournisseur"],
                        Nom = dr["Nom"].ToString(),
                        Telephone = dr["Telephone"].ToString(),
                        Email = dr["Email"].ToString()
                    };
                }
            }
            return f;
        }

        public void Add(Fournisseur f)
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand(
                    "INSERT INTO Fournisseurs(Nom,Telephone,Email) VALUES(@Nom,@Tel,@Email)", cn);
                cmd.Parameters.AddWithValue("@Nom", f.Nom);
                cmd.Parameters.AddWithValue("@Tel", f.Telephone);
                cmd.Parameters.AddWithValue("@Email", f.Email);
                cmd.ExecuteNonQuery();
            }
        }

        public void Update(Fournisseur f)
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand(
                    "UPDATE Fournisseurs SET Nom=@Nom, Telephone=@Tel, Email=@Email WHERE IdFournisseur=@Id", cn);
                cmd.Parameters.AddWithValue("@Nom", f.Nom);
                cmd.Parameters.AddWithValue("@Tel", f.Telephone);
                cmd.Parameters.AddWithValue("@Email", f.Email);
                cmd.Parameters.AddWithValue("@Id", f.IdFournisseur);
                cmd.ExecuteNonQuery();
            }
        }

        public void Delete(int id)
        {
            using (var cn = new SqlConnection(cs))
            {
                cn.Open();
                var cmd = new SqlCommand("DELETE FROM Fournisseurs WHERE IdFournisseur=@Id", cn);
                cmd.Parameters.AddWithValue("@Id", id);
                cmd.ExecuteNonQuery();
            }
        }
    }
}
